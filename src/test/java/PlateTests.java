import cn.hutool.json.JSONUtil;
import com.zeeyeh.quyvera.Application;
import com.zeeyeh.quyvera.model.dto.plate.PlateCreateDto;
import com.zeeyeh.quyvera.model.dto.plate.PlatePageQueryDto;
import com.zeeyeh.quyvera.model.dto.plate.PlateUpdateDto;
import com.zeeyeh.quyvera.model.enums.PlateStatus;
import com.zeeyeh.quyvera.model.vo.PlateVo;
import com.zeeyeh.quyvera.service.PlateService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * @author Qinloren
 * @date 2026/12/24 12:50
 */
@SpringBootTest(classes = Application.class)
@ActiveProfiles("dev")
public class PlateTests {

    @Autowired
    private PlateService plateService;

    @Test
    void testCreatePlate() {
        PlateVo codePlate = plateService.createPlate(new PlateCreateDto(
                0L,
                "技术交流",
                "<p>讨论编程技术、开发经验和技术实践。</p>",
                "code",
                "",
                1,
                PlateStatus.ACTIVE
        ));
        System.out.println("板块创建完成: " + codePlate);
        PlateVo javaPlate = plateService.createPlate(new PlateCreateDto(
                codePlate.getId(),
                "Java",
                "<p>Java 编程语言、开发工具及生态相关讨论。</p>",
                "java",
                "",
                1,
                PlateStatus.ACTIVE
        ));
        System.out.println("板块创建完成: " + javaPlate);
        PlateVo springbootPlate = plateService.createPlate(new PlateCreateDto(
                javaPlate.getId(),
                "Spring Boot",
                "<p>Spring Boot 应用开发、自动配置和微服务实践。</p>",
                "spring-boot",
                "",
                1,
                PlateStatus.ACTIVE
        ));
        System.out.println("板块创建完成: " + springbootPlate);
        PlateVo springsecurityPlate = plateService.createPlate(new PlateCreateDto(
                springbootPlate.getId(),
                "Spring Security",
                "<p>Spring Security 认证、授权及安全体系。</p>",
                "spring-security",
                "",
                1,
                PlateStatus.ACTIVE
        ));
        System.out.println("板块创建完成: " + springsecurityPlate);
        PlateVo springcloudPlate = plateService.createPlate(new PlateCreateDto(
                javaPlate.getId(),
                "Spring Cloud",
                "<p>微服务架构、服务治理与分布式系统。</p>",
                "spring-cloud",
                "",
                2,
                PlateStatus.ACTIVE
        ));
        System.out.println("板块创建完成: " + springcloudPlate);
        PlateVo jvmPlate = plateService.createPlate(new PlateCreateDto(
                javaPlate.getId(),
                "JVM",
                "<p>JVM 原理、垃圾回收和性能调优。</p>",
                "jvm",
                "",
                3,
                PlateStatus.ACTIVE
        ));
        System.out.println("板块创建完成: " + jvmPlate);
        PlateVo pythonPlate = plateService.createPlate(new PlateCreateDto(
                codePlate.getId(),
                "Python",
                "<p>Python 语言、自动化、数据处理及 Web 开发。</p>",
                "python",
                "",
                2,
                PlateStatus.ACTIVE
        ));
        System.out.println("板块创建完成: " + pythonPlate);
        PlateVo djangoPlate = plateService.createPlate(new PlateCreateDto(
                pythonPlate.getId(),
                "Django",
                "<p>Django Web 框架开发与实践。</p>",
                "django",
                "",
                1,
                PlateStatus.ACTIVE
        ));
        System.out.println("板块创建完成: " + djangoPlate);
        PlateVo fastapiPlate = plateService.createPlate(new PlateCreateDto(
                pythonPlate.getId(),
                "FastAPI",
                "<p>FastAPI 异步 Web 开发与 API 设计。</p>",
                "fastapi",
                "",
                2,
                PlateStatus.ACTIVE
        ));
        System.out.println("板块创建完成: " + fastapiPlate);
        PlateVo databasePlate = plateService.createPlate(new PlateCreateDto(
                codePlate.getId(),
                "数据库",
                "<p>数据库设计、SQL 优化、事务与存储引擎。</p>",
                "database",
                "",
                3,
                PlateStatus.ACTIVE
        ));
        System.out.println("板块创建完成: " + databasePlate);
        PlateVo postgresqlPlate = plateService.createPlate(new PlateCreateDto(
                databasePlate.getId(),
                "PostgreSQL",
                "<p>PostgreSQL 数据库设计、查询优化及高级特性。</p>",
                "postgresql",
                "",
                1,
                PlateStatus.ACTIVE
        ));
        System.out.println("板块创建完成: " + postgresqlPlate);
        PlateVo mysqlPlate = plateService.createPlate(new PlateCreateDto(
                databasePlate.getId(),
                "MySQL",
                "<p>MySQL 数据库管理与性能优化。</p>",
                "mysql",
                "",
                2,
                PlateStatus.ACTIVE
        ));
        System.out.println("板块创建完成: " + mysqlPlate);
        PlateVo frontendPlate = plateService.createPlate(new PlateCreateDto(
                codePlate.getId(),
                "前端开发",
                "<p>探索现代前端框架、工程化和浏览器技术。</p>",
                "frontend",
                "",
                4,
                PlateStatus.ACTIVE
        ));
        System.out.println("板块创建完成: " + frontendPlate);
        PlateVo vuePlate = plateService.createPlate(new PlateCreateDto(
                frontendPlate.getId(),
                "Vue.js",
                "<p>Vue.js 生态、组件开发和前端工程化。</p>",
                "vue",
                "",
                1,
                PlateStatus.ACTIVE
        ));
        System.out.println("板块创建完成: " + vuePlate);
        PlateVo reactPlate = plateService.createPlate(new PlateCreateDto(
                frontendPlate.getId(),
                "React",
                "<p>React 组件设计、Hooks 和前端应用开发。</p>",
                "react",
                "",
                2,
                PlateStatus.ACTIVE
        ));
        System.out.println("板块创建完成: " + reactPlate);
        PlateVo lifePlate = plateService.createPlate(new PlateCreateDto(
                0L,
                "开发者生活",
                "<p>分享开发者的日常生活、学习经历与职业成长。</p>",
                "developer-life",
                "",
                2,
                PlateStatus.ACTIVE
        ));
        System.out.println("板块创建完成: " + lifePlate);
        PlateVo dailyPlate = plateService.createPlate(new PlateCreateDto(
                lifePlate.getId(),
                "日常分享",
                "<p>分享生活中的有趣事情。</p>",
                "daily",
                "",
                1,
                PlateStatus.ACTIVE
        ));
        System.out.println("板块创建完成: " + dailyPlate);
        PlateVo learningPlate = plateService.createPlate(new PlateCreateDto(
                lifePlate.getId(),
                "学习交流",
                "<p>分享学习方法、学习资源和成长经验。</p>",
                "learning",
                "",
                2,
                PlateStatus.ACTIVE
        ));
        System.out.println("板块创建完成: " + learningPlate);
        PlateVo careerPlate = plateService.createPlate(new PlateCreateDto(
                lifePlate.getId(),
                "职业发展",
                "<p>讨论职业规划、求职和职场经验。</p>",
                "career",
                "",
                3,
                PlateStatus.ACTIVE
        ));
        System.out.println("板块创建完成: " + careerPlate);
        PlateVo communityPlate = plateService.createPlate(new PlateCreateDto(
                0L,
                "社区事务",
                "<p>了解社区公告，参与社区建设，反馈使用问题。</p>",
                "community",
                "",
                3,
                PlateStatus.ACTIVE
        ));
        System.out.println("板块创建完成: " + communityPlate);
        PlateVo announcementPlate = plateService.createPlate(new PlateCreateDto(
                communityPlate.getId(),
                "社区公告",
                "<p>发布 Quyvera 社区的重要公告和更新。</p>",
                "announcement",
                "",
                1,
                PlateStatus.ACTIVE
        ));
        System.out.println("板块创建完成: " + announcementPlate);
        PlateVo feedbackPlate = plateService.createPlate(new PlateCreateDto(
                communityPlate.getId(),
                "意见反馈",
                "<p>提交建议、反馈问题，帮助社区持续改进。</p>",
                "feedback",
                "",
                2,
                PlateStatus.ACTIVE
        ));
        System.out.println("板块创建完成: " + feedbackPlate);
        PlateVo experimentalPlate = plateService.createPlate(new PlateCreateDto(
                0L,
                "实验性板块",
                "<p>用于测试和体验尚未正式开放的社区功能。</p>",
                "experimental",
                "",
                4,
                PlateStatus.ACTIVE
        ));
        System.out.println("板块创建完成: " + experimentalPlate);
    }

    @Test
    void testUpdatePlate() {
        System.out.println(JSONUtil.toJsonStr(plateService.updatePlate(2135969178065211392L, PlateUpdateDto.builder()
                        .status(PlateStatus.DISABLED)
                .build())));
    }

    @Test
    void testPageQuery() {
        System.out.println(JSONUtil.toJsonStr(plateService.pageQuery(PlatePageQueryDto.builder()
                        .name("p")
                .build())));
    }

    @Test
    void testGetPlateRelations() {
        System.out.println(JSONUtil.toJsonStr(plateService.getPlateRelations(2135969176739811328L)));
    }
}
