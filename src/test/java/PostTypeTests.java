import com.alibaba.fastjson2.JSON;
import com.zeeyeh.quyvera.Application;
import com.zeeyeh.quyvera.model.dto.post.PostTypeCreateDto;
import com.zeeyeh.quyvera.model.dto.post.PostTypeUpdateDto;
import com.zeeyeh.quyvera.service.PostTypeService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * @author Qinloren
 * @date 2026/12/26 15:56
 */
@SpringBootTest(classes = Application.class)
@ActiveProfiles("dev")
public class PostTypeTests {

    @Autowired
    private PostTypeService postTypeService;

    @Test
    void testCreatePostType() {
        System.out.println("帖子类型创建成功:" + postTypeService.createPostType(new PostTypeCreateDto(
                "article", "技术文章", "用于发布技术教程、开发经验和技术分享", "article-detail", JSON.parseObject("{\"fields\":[{\"key\":\"cover\",\"label\":\"封面图片\",\"type\":\"image\",\"required\":false},{\"key\":\"tags\",\"label\":\"文章标签\",\"type\":\"tags\",\"required\":false}]}"), 1, true
        )));
        System.out.println("帖子类型创建成功:" + postTypeService.createPostType(new PostTypeCreateDto(
                "question", "技术问答", "用于提出技术问题并获取其他用户的解答", "question-detail", JSON.parseObject("{\"fields\":[{\"key\":\"technology\",\"label\":\"相关技术\",\"type\":\"text\",\"required\":false},{\"key\":\"code\",\"label\":\"代码片段\",\"type\":\"code\",\"required\":false}]}"), 2, true
        )));
        System.out.println("帖子类型创建成功:" + postTypeService.createPostType(new PostTypeCreateDto(
                "resource", "资源分享", "用于分享开发工具、开源项目和学习资源", "resource-detail", JSON.parseObject("{\"fields\":[{\"key\":\"resourceUrl\",\"label\":\"资源地址\",\"type\":\"url\",\"required\":true},{\"key\":\"resourceType\",\"label\":\"资源类型\",\"type\":\"select\",\"required\":true,\"options\":[\"工具\",\"项目\",\"教程\",\"其他\"]}]}"), 3, true
        )));
        System.out.println("帖子类型创建成功:" + postTypeService.createPostType(new PostTypeCreateDto(
                "experience", "经验分享", "用于分享个人经验、实践总结和解决方案", "experience-detail", JSON.parseObject("{\"fields\":[{\"key\":\"difficulty\",\"label\":\"难度等级\",\"type\":\"select\",\"required\":false,\"options\":[\"初级\",\"中级\",\"高级\"]}]}"), 4, true
        )));
    }

    @Test
    void testUpdatePostType() {
        System.out.println("帖子类型更新成功:" + postTypeService.updatePostType(2136741256381042688L, new PostTypeUpdateDto(
                "", "技术专栏", "用于发布原创技术文章、开发教程和深度技术分析", "technical-article-detail", JSON.parseObject("{\"fields\":[{\"key\":\"cover\",\"label\":\"文章封面\",\"type\":\"image\",\"required\":true},{\"key\":\"tags\",\"label\":\"技术标签\",\"type\":\"tags\",\"required\":false}]}"), 10, null
        )));
    }
}
