import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zeeyeh.quyvera.Application;
import com.zeeyeh.quyvera.model.domain.PageResult;
import com.zeeyeh.quyvera.model.domain.Post;
import com.zeeyeh.quyvera.model.domain.Report;
import com.zeeyeh.quyvera.model.domain.User;
import com.zeeyeh.quyvera.model.dto.report.ReportAdminPageQueryDto;
import com.zeeyeh.quyvera.model.dto.report.ReportCreateDto;
import com.zeeyeh.quyvera.model.dto.report.ReportHandleDto;
import com.zeeyeh.quyvera.model.dto.report.ReportPageQueryDto;
import com.zeeyeh.quyvera.model.enums.ReportReasonType;
import com.zeeyeh.quyvera.model.enums.ReportStatus;
import com.zeeyeh.quyvera.model.enums.ReportTargetType;
import com.zeeyeh.quyvera.model.vo.ReportAdminVo;
import com.zeeyeh.quyvera.model.vo.ReportVo;
import com.zeeyeh.quyvera.service.PostService;
import com.zeeyeh.quyvera.service.ReportService;
import com.zeeyeh.quyvera.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @author Qinloren
 * @date 2026/12/29 11:19
 */
@SpringBootTest(classes = Application.class)
@ActiveProfiles("dev")
@Transactional
public class ReportTests {

    @Autowired
    private ReportService reportService;

    @Autowired
    private UserService userService;

    @Autowired
    private PostService postService;

    /**
     * 测试举报者
     */
    private User reporter;

    /**
     * 测试帖子
     */
    private Post post;

    private Long reporterId;

    private Long postId;


    /**
     * 初始化测试数据
     */
    @BeforeEach
    void setUp() {
        // 获取一个已有用户
        reporter = userService.lambdaQuery()
                .last("LIMIT 1")
                .one();

        // 获取一个已有帖子
        post = postService.lambdaQuery()
                .last("LIMIT 1")
                .one();

        assertNotNull(reporter, "测试数据库至少需要存在一个用户");
        assertNotNull(post, "测试数据库至少需要存在一个帖子");

        reporterId = reporter.getId();
        postId = post.getId();

        // 清理相同用户对相同目标的待处理举报
        reportService.remove(new LambdaQueryWrapper<Report>()
                .eq(Report::getReporterId, reporterId)
                .eq(Report::getTargetType, ReportTargetType.POST)
                .eq(Report::getTargetId, postId)
                .eq(Report::getStatus, ReportStatus.PENDING));
    }


    /**
     * 构建帖子举报请求
     */
    private ReportCreateDto buildCreateDto() {
        ReportCreateDto dto = new ReportCreateDto();

        dto.setTargetType(ReportTargetType.POST);
        dto.setTargetId(postId);
        dto.setReasonType(ReportReasonType.OTHER);
        dto.setDescription("测试举报：存在违规内容");

        return dto;
    }


    /**
     * 构建分页查询参数
     */
    private ReportPageQueryDto buildMyPageQueryDto() {
        ReportPageQueryDto dto = new ReportPageQueryDto();

        dto.setPageNumber(1L);
        dto.setPageSize(10L);
        dto.setTargetType(ReportTargetType.POST);

        return dto;
    }


    /**
     * 构建管理员分页查询参数
     */
    private ReportAdminPageQueryDto buildAdminPageQueryDto() {
        ReportAdminPageQueryDto dto = new ReportAdminPageQueryDto();

        dto.setPageNumber(1L);
        dto.setPageSize(10L);
        dto.setReporterId(reporterId);
        dto.setTargetType(ReportTargetType.POST);
        dto.setTargetId(postId);

        return dto;
    }


    /**
     * 创建一条测试举报
     */
    private Report createTestReport() {
        reportService.createReport(reporterId, buildCreateDto());

        return reportService.lambdaQuery()
                .eq(Report::getReporterId, reporterId)
                .eq(Report::getTargetType, ReportTargetType.POST)
                .eq(Report::getTargetId, postId)
                .eq(Report::getStatus, ReportStatus.PENDING)
                .one();
    }


    // =====================================================
    // 举报提交测试
    // =====================================================

    /**
     * 测试正常提交举报
     */
    @Test
    @DisplayName("提交举报")
    void testCreateReport() {
        ReportCreateDto dto = buildCreateDto();

        assertDoesNotThrow(() -> reportService.createReport(reporterId, dto));

        Report report = reportService.lambdaQuery()
                .eq(Report::getReporterId, reporterId)
                .eq(Report::getTargetType, ReportTargetType.POST)
                .eq(Report::getTargetId, postId)
                .eq(Report::getStatus, ReportStatus.PENDING)
                .one();

        assertNotNull(report);
        assertEquals(reporterId, report.getReporterId());
        assertEquals(ReportTargetType.POST, report.getTargetType());
        assertEquals(postId, report.getTargetId());
        assertEquals(ReportReasonType.OTHER, report.getReasonType());
        assertEquals(ReportStatus.PENDING, report.getStatus());
        assertNotNull(report.getCreateTime());
    }


    /**
     * 测试重复提交举报
     */
    @Test
    @DisplayName("重复举报")
    void testDuplicateReport() {
        ReportCreateDto dto = buildCreateDto();

        reportService.createReport(reporterId, dto);

        assertThrows(RuntimeException.class,
                () -> reportService.createReport(reporterId, dto));
    }


    /**
     * 测试举报自己
     */
    @Test
    @DisplayName("举报自己")
    void testReportSelf() {
        ReportCreateDto dto = buildCreateDto();

        dto.setTargetType(ReportTargetType.USER);
        dto.setTargetId(reporterId);

        assertThrows(RuntimeException.class,
                () -> reportService.createReport(reporterId, dto));
    }


    /**
     * 测试其他举报原因未填写说明
     */
    @Test
    @DisplayName("其他举报原因未填写说明")
    void testOtherReasonWithoutDescription() {
        ReportCreateDto dto = buildCreateDto();

        dto.setDescription("   ");

        assertThrows(RuntimeException.class,
                () -> reportService.createReport(reporterId, dto));
    }


    /**
     * 测试举报不存在的目标
     */
    @Test
    @DisplayName("举报不存在的目标")
    void testReportNonexistentTarget() {
        ReportCreateDto dto = buildCreateDto();

        dto.setTargetId(Long.MAX_VALUE);

        assertThrows(RuntimeException.class,
                () -> reportService.createReport(reporterId, dto));
    }


    // =====================================================
    // 用户端举报查询测试
    // =====================================================

    /**
     * 测试我的举报分页查询
     */
    @Test
    @DisplayName("我的举报分页查询")
    void testPageMyReports() {
        createTestReport();

        ReportPageQueryDto dto = buildMyPageQueryDto();

        PageResult<ReportVo> result =
                reportService.pageMyReports(reporterId, dto);

        assertNotNull(result);
        assertFalse(result.getResults().isEmpty());

        assertTrue(result.getResults().stream()
                .anyMatch(vo -> vo.getTargetId().equals(postId)));
    }


    /**
     * 测试我的举报详情查询
     */
    @Test
    @DisplayName("我的举报详情")
    void testGetMyReport() {
        Report report = createTestReport();

        ReportVo vo = reportService.getMyReport(reporterId, report.getId());

        assertNotNull(vo);
        assertEquals(report.getId(), vo.getId());
        assertEquals(ReportTargetType.POST, vo.getTargetType());
        assertEquals(postId, vo.getTargetId());
        assertEquals(ReportStatus.PENDING, vo.getStatus());
    }


    /**
     * 测试查询其他用户的举报详情
     */
    @Test
    @DisplayName("查询其他用户的举报详情")
    void testGetOtherUserReport() {
        Report report = createTestReport();

        assertThrows(RuntimeException.class,
                () -> reportService.getMyReport(reporterId + 1, report.getId()));
    }


    // =====================================================
    // 管理员举报查询测试
    // =====================================================

    /**
     * 测试管理员举报分页查询
     */
    @Test
    @DisplayName("管理员举报分页查询")
    void testPageAdminReports() {
        Report report = createTestReport();

        // 先处理举报，测试管理员、举报者和目标信息的批量转换
        ReportHandleDto handleDto = new ReportHandleDto();
        handleDto.setStatus(ReportStatus.ACCEPTED);
        handleDto.setHandleRemark("测试审核通过");

        reportService.handleReport(reporterId, report.getId(), handleDto);

        ReportAdminPageQueryDto dto = buildAdminPageQueryDto();
        dto.setStatus(ReportStatus.ACCEPTED);

        PageResult<ReportAdminVo> result =
                reportService.pageAdminReports(dto);

        assertNotNull(result);

        List<ReportAdminVo> records = result.getResults();

        assertFalse(records.isEmpty());

        ReportAdminVo vo = records.stream()
                .filter(item -> item.getId().equals(report.getId()))
                .findFirst()
                .orElseThrow();

        assertEquals(reporter.getUsername(), vo.getReporterUsername());
        assertEquals(reporter.getUsername(), vo.getHandlerUsername());
        assertNotNull(vo.getTargetSummary());
        assertEquals(ReportStatus.ACCEPTED, vo.getStatus());
    }


    /**
     * 测试管理员举报详情
     */
    @Test
    @DisplayName("管理员举报详情")
    void testGetAdminReportDetail() {
        Report report = createTestReport();

        ReportAdminVo vo =
                reportService.getAdminReportDetail(report.getId());

        assertNotNull(vo);
        assertEquals(report.getId(), vo.getId());
        assertEquals(reporterId, vo.getReporterId());
        assertEquals(reporter.getUsername(), vo.getReporterUsername());
        assertNotNull(vo.getTargetSummary());
    }


    /**
     * 测试查询不存在的举报
     */
    @Test
    @DisplayName("管理员查询不存在的举报")
    void testGetNonexistentAdminReport() {
        assertThrows(RuntimeException.class,
                () -> reportService.getAdminReportDetail(Long.MAX_VALUE));
    }


    // =====================================================
    // 举报审核测试
    // =====================================================

    /**
     * 测试审核通过
     */
    @Test
    @DisplayName("审核通过")
    void testHandleReportAccepted() {
        Report report = createTestReport();

        ReportHandleDto dto = new ReportHandleDto();
        dto.setStatus(ReportStatus.ACCEPTED);
        dto.setHandleRemark("内容确实存在违规");

        assertDoesNotThrow(() ->
                reportService.handleReport(reporterId, report.getId(), dto));

        Report updatedReport = reportService.getById(report.getId());

        assertNotNull(updatedReport);
        assertEquals(ReportStatus.ACCEPTED, updatedReport.getStatus());
        assertEquals(reporterId, updatedReport.getHandlerId());
        assertEquals("内容确实存在违规", updatedReport.getHandleRemark());
        assertNotNull(updatedReport.getHandledTime());
    }


    /**
     * 测试审核驳回
     */
    @Test
    @DisplayName("审核驳回")
    void testHandleReportRejected() {
        Report report = createTestReport();

        ReportHandleDto dto = new ReportHandleDto();
        dto.setStatus(ReportStatus.REJECTED);
        dto.setHandleRemark("举报内容不成立");

        assertDoesNotThrow(() ->
                reportService.handleReport(reporterId, report.getId(), dto));

        Report updatedReport = reportService.getById(report.getId());

        assertEquals(ReportStatus.REJECTED, updatedReport.getStatus());
        assertEquals("举报内容不成立", updatedReport.getHandleRemark());
    }


    /**
     * 测试重复审核
     */
    @Test
    @DisplayName("重复审核")
    void testHandleReportRepeatedly() {
        Report report = createTestReport();

        ReportHandleDto dto = new ReportHandleDto();
        dto.setStatus(ReportStatus.ACCEPTED);

        reportService.handleReport(reporterId, report.getId(), dto);

        assertThrows(RuntimeException.class,
                () -> reportService.handleReport(reporterId, report.getId(), dto));
    }


    /**
     * 测试非法审核状态
     */
    @Test
    @DisplayName("非法审核状态")
    void testHandleReportInvalidStatus() {
        Report report = createTestReport();

        ReportHandleDto dto = new ReportHandleDto();
        dto.setStatus(ReportStatus.PENDING);

        assertThrows(RuntimeException.class,
                () -> reportService.handleReport(reporterId, report.getId(), dto));
    }

}