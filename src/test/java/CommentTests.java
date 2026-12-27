import com.zeeyeh.quyvera.Application;
import com.zeeyeh.quyvera.model.dto.comment.CommentAuditDto;
import com.zeeyeh.quyvera.model.dto.comment.CommentCreateDto;
import com.zeeyeh.quyvera.model.dto.comment.CommentUpdateDto;
import com.zeeyeh.quyvera.model.enums.CommentStatus;
import com.zeeyeh.quyvera.service.CommentService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * @author Qinloren
 * @date 2026/12/26 21:01
 */
@SpringBootTest(classes = Application.class)
@ActiveProfiles("dev")
public class CommentTests {

    @Autowired
    private CommentService commentService;

    @Test
    void testCreateComment() {
        System.out.println("评论创建成功: " + commentService.createComment(new CommentCreateDto(
                2136746979483627520L, 2135046792688046080L, null, null, "确实如此，我也有同样的看法。", CommentStatus.PENDING, null, null
        )));
        System.out.println("评论创建成功: " + commentService.createComment(new CommentCreateDto(
                2136746979483627520L, 2135725416437157888L, null, null, "这个问题我之前也遇到过。", CommentStatus.PENDING, null, null
        )));
        System.out.println("评论创建成功: " + commentService.createComment(new CommentCreateDto(
                2136746979483627520L, 2135046792688046080L, 2136814099147952128L, 2135046792688046080L, "感谢分享，受益匪浅。", CommentStatus.PENDING, null, null
        )));
        System.out.println("评论创建成功: " + commentService.createComment(new CommentCreateDto(
                2136746979483627520L, 2135046792688046080L, 2136814099147952128L, 2135725416437157888L, "可以再详细解释一下这一部分吗？", CommentStatus.PENDING, null, null
        )));
        System.out.println("评论创建成功: " + commentService.createComment(new CommentCreateDto(
                2136746979483627520L, 2135046792688046080L, 2136814488098365440L, 2135046792688046080L, "我补充一点自己的理解。", CommentStatus.PENDING, null, null
        )));
    }

    @Test
    void testUpdateComment() {
        System.out.println("评论更新成功: " + commentService.updateComment(2136815064223768576L, new CommentUpdateDto(
                null, null, null, null, "这是一条修改后的评论内容，测试更新功能。", null, null, null
        )));
    }

    @Test
    void testAuditComment() {
        commentService.auditComment(new CommentAuditDto(
                2136815063946944512L, CommentStatus.PUBLISHED
        ));
        System.out.println("评论审核成功");
        commentService.auditComment(new CommentAuditDto(
                2136815064223768576L, CommentStatus.REJECTED
        ));
        System.out.println("评论审核成功");
    }
}
