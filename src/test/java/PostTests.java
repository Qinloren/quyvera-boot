import com.zeeyeh.quyvera.Application;
import com.zeeyeh.quyvera.model.dto.post.PostCreateDto;
import com.zeeyeh.quyvera.model.dto.post.PostUpdateDto;
import com.zeeyeh.quyvera.model.enums.PostStatus;
import com.zeeyeh.quyvera.service.PostService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * @author Qinloren
 * @date 2026/12/26 15:54
 */
@SpringBootTest(classes = Application.class)
@ActiveProfiles("dev")
public class PostTests {

    @Autowired
    private PostService postService;

    @Test
    void testCreatePost() {
        System.out.println("帖子创建成功:" + postService.createPost(new PostCreateDto(
                2135046792688046080L, 2135969176198746112L,
                "Spring Boot 3.x 项目实战：从零搭建 RESTful API",
                "本文介绍如何使用 Spring Boot 3.x 搭建一个完整的 RESTful API 项目。",
                "# Spring Boot 3.x 项目实战\n\n## 一、项目介绍\n\nSpring Boot 是一个基于 Spring 框架的快速开发框架。\n\n## 二、项目搭建\n\n使用 Spring Initializr 创建项目。\n\n## 三、接口开发\n\n使用 Spring MVC 编写 RESTful API。\n\n## 四、数据库集成\n\n使用 MyBatis-Plus 操作 PostgreSQL。",
                2136741256381042688L, PostStatus.PENDING, false, false, false
        )));
    }

    @Test
    void testUpdatePost() {
        System.out.println("帖子更新成功: " + postService.updatePost(2136746979483627520L, new PostUpdateDto(
                null,null,
                "Spring Boot 3.x 实战：构建完整的 RESTful API",
                "更新后的文章摘要，介绍 Spring Boot 3.x、MyBatis-Plus 和 PostgreSQL 的整合实践。",
                "# Spring Boot 3.x 实战\\n\\n## 一、项目介绍\\n\\n本项目使用 Spring Boot 3.x 构建。\\n\\n## 二、技术栈\\n\\n- Spring Boot\\n- MyBatis-Plus\\n- PostgreSQL\\n- Redis\\n\\n## 三、开发实践\\n\\n实现统一响应、异常处理、参数校验和权限控制。",
                null, null, null, null, null, null, null, null, null
        )));
    }
}
