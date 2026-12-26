import com.zeeyeh.quyvera.Application;
import com.zeeyeh.quyvera.model.enums.LikeTargetType;
import com.zeeyeh.quyvera.service.LikeService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @author Qinloren
 * @date 2026/12/26 22:45
 */
@SpringBootTest(classes = Application.class)
@ActiveProfiles("dev")
public class LikeTests {

    @Autowired
    private LikeService likeService;

    private static final Long USER_ID = 2135046792688046080L;

    private static final Long POST_ID = 2136746979483627520L;

    private static final Long COMMENT_ID = 2136814099147952128L;

    /**
     * 测试帖子点赞
     */
    @Test
    void testPostLike() {
        likeService.like(USER_ID, LikeTargetType.POST, POST_ID);

        assertTrue(likeService.isLike(
                USER_ID, LikeTargetType.POST, POST_ID
        ));

        System.out.println("帖子点赞成功");
    }

    /**
     * 测试评论点赞
     */
    @Test
    void testCommentLike() {
        likeService.like(USER_ID, LikeTargetType.COMMENT, COMMENT_ID);

        assertTrue(likeService.isLike(
                USER_ID, LikeTargetType.COMMENT, COMMENT_ID
        ));

        System.out.println("评论点赞成功");
    }

    /**
     * 测试取消帖子点赞
     */
    @Test
    void testPostUnlike() {
        likeService.unlike(USER_ID, LikeTargetType.POST, POST_ID);

        assertFalse(likeService.isLike(
                USER_ID, LikeTargetType.POST, POST_ID
        ));

        System.out.println("取消帖子点赞成功");
    }

    /**
     * 测试取消评论点赞
     */

    @Test
    void testCommentUnlike() {

        // 确保先存在点赞记录
        likeService.like(
                USER_ID,
                LikeTargetType.COMMENT,
                COMMENT_ID
        );

        // 取消点赞
        likeService.unlike(
                USER_ID,
                LikeTargetType.COMMENT,
                COMMENT_ID
        );

        // 验证点赞记录已经删除
        assertFalse(likeService.isLike(
                USER_ID,
                LikeTargetType.COMMENT,
                COMMENT_ID
        ));

        System.out.println("评论取消点赞测试通过");
    }


    /**
     * 测试重复点赞
     */
    @Test
    void testRepeatLike() {
        likeService.like(USER_ID, LikeTargetType.POST, POST_ID);
        likeService.like(USER_ID, LikeTargetType.POST, POST_ID);

        assertTrue(likeService.isLike(
                USER_ID, LikeTargetType.POST, POST_ID
        ));

        System.out.println("重复点赞测试通过");
    }

    /**
     * 测试重复取消点赞
     */

    @Test
    void testRepeatUnlike() {

        // 先点赞
        likeService.like(
                USER_ID,
                LikeTargetType.POST,
                POST_ID
        );

        // 第一次取消
        likeService.unlike(
                USER_ID,
                LikeTargetType.POST,
                POST_ID
        );

        // 第二次取消，不应该抛出异常
        likeService.unlike(
                USER_ID,
                LikeTargetType.POST,
                POST_ID
        );

        // 验证最终状态
        assertFalse(likeService.isLike(
                USER_ID,
                LikeTargetType.POST,
                POST_ID
        ));

        System.out.println("重复取消点赞测试通过");
    }


    /**
     * 测试点赞数量
     */
    @Test
    void testCountLikes() {
        Long count = likeService.countLikes(
                LikeTargetType.POST, POST_ID
        );

        assertNotNull(count);
        assertTrue(count >= 0);

        System.out.println("帖子点赞数量：" + count);
    }
}