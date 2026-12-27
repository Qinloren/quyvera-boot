import com.zeeyeh.quyvera.Application;
import com.zeeyeh.quyvera.model.enums.FavoriteTargetType;
import com.zeeyeh.quyvera.model.vo.FavoriteVo;
import com.zeeyeh.quyvera.service.FavoriteService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @author Qinloren
 * @date 2026/12/27 14:19
 */
@SpringBootTest(classes = Application.class)
@ActiveProfiles("dev")
public class FavoriteTests {

    @Autowired
    private FavoriteService favoriteService;

    private static final Long USER_ID = 2135046792688046080L;

    private static final Long POST_ID = 2136746979483627520L;

    private static final Long COMMENT_ID = 2136814099147952128L;

    /**
     * 测试帖子收藏
     */
    @Test
    void testPostFavorite() {
        favoriteService.favorite(
                USER_ID, FavoriteTargetType.POST, POST_ID
        );

        assertTrue(favoriteService.isFavorite(
                USER_ID, FavoriteTargetType.POST, POST_ID
        ));

        System.out.println("帖子收藏成功");
    }

    /**
     * 测试评论收藏
     */
    @Test
    void testCommentFavorite() {
        favoriteService.favorite(
                USER_ID, FavoriteTargetType.COMMENT, COMMENT_ID
        );

        assertTrue(favoriteService.isFavorite(
                USER_ID, FavoriteTargetType.COMMENT, COMMENT_ID
        ));

        System.out.println("评论收藏成功");
    }

    /**
     * 测试取消帖子收藏
     */
    @Test
    void testPostUnfavorite() {
        // 确保先存在收藏记录
        favoriteService.favorite(
                USER_ID, FavoriteTargetType.POST, POST_ID
        );

        // 取消收藏
        favoriteService.unfavorite(
                USER_ID, FavoriteTargetType.POST, POST_ID
        );

        assertFalse(favoriteService.isFavorite(
                USER_ID, FavoriteTargetType.POST, POST_ID
        ));

        System.out.println("取消帖子收藏成功");
    }

    /**
     * 测试取消评论收藏
     */
    @Test
    void testCommentUnfavorite() {
        // 确保先存在收藏记录
        favoriteService.favorite(
                USER_ID, FavoriteTargetType.COMMENT, COMMENT_ID
        );

        // 取消收藏
        favoriteService.unfavorite(
                USER_ID, FavoriteTargetType.COMMENT, COMMENT_ID
        );

        assertFalse(favoriteService.isFavorite(
                USER_ID, FavoriteTargetType.COMMENT, COMMENT_ID
        ));

        System.out.println("取消评论收藏成功");
    }

    /**
     * 测试重复收藏
     */
    @Test
    void testRepeatFavorite() {
        favoriteService.favorite(
                USER_ID, FavoriteTargetType.POST, POST_ID
        );

        favoriteService.favorite(
                USER_ID, FavoriteTargetType.POST, POST_ID
        );

        assertTrue(favoriteService.isFavorite(
                USER_ID, FavoriteTargetType.POST, POST_ID
        ));

        System.out.println("重复收藏测试通过");
    }

    /**
     * 测试重复取消收藏
     */
    @Test
    void testRepeatUnfavorite() {
        // 先收藏
        favoriteService.favorite(
                USER_ID, FavoriteTargetType.POST, POST_ID
        );

        // 第一次取消
        favoriteService.unfavorite(
                USER_ID, FavoriteTargetType.POST, POST_ID
        );

        // 第二次取消，不应该抛出异常
        favoriteService.unfavorite(
                USER_ID, FavoriteTargetType.POST, POST_ID
        );

        assertFalse(favoriteService.isFavorite(
                USER_ID, FavoriteTargetType.POST, POST_ID
        ));

        System.out.println("重复取消收藏测试通过");
    }

    /**
     * 测试批量查询收藏状态
     */
    @Test
    void testBatchIsFavorite() {
        // 确保帖子已经收藏
        favoriteService.favorite(
                USER_ID, FavoriteTargetType.POST, POST_ID
        );

        List<FavoriteVo> favorites =
                favoriteService.batchIsFavorite(
                        USER_ID,
                        FavoriteTargetType.POST,
                        List.of(POST_ID, POST_ID + 1)
                );

        assertNotNull(favorites);
        assertFalse(favorites.isEmpty());

        System.out.println("批量查询收藏测试通过，查询结果数量：" + favorites.size());
    }

    /**
     * 测试帖子收藏数量
     */
    @Test
    void testCountFavorites() {
        long count = favoriteService.countFavorites(
                FavoriteTargetType.POST, POST_ID
        );

        assertTrue(count >= 0);

        System.out.println("帖子收藏数量：" + count);
    }

    /**
     * 测试评论收藏数量
     */
    @Test
    void testCountCommentFavorites() {
        long count = favoriteService.countFavorites(
                FavoriteTargetType.COMMENT, COMMENT_ID
        );

        assertTrue(count >= 0);

        System.out.println("评论收藏数量：" + count);
    }
}