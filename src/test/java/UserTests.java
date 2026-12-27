import com.zeeyeh.quyvera.Application;
import com.zeeyeh.quyvera.model.dto.auth.UserCreateDto;
import com.zeeyeh.quyvera.model.enums.UserStatus;
import com.zeeyeh.quyvera.model.vo.UserVo;
import com.zeeyeh.quyvera.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * 用户测试
 * @author Qinloren
 * @date 2026/12/21 23:53
 */
@SpringBootTest(classes = Application.class)
@ActiveProfiles("dev")
public class UserTests {


    @Autowired
    private UserService userService;

    @Test
    void testCreateUser() {
        UserCreateDto dto = new UserCreateDto();
        dto.setUsername("admin");
        dto.setPassword("ADmin123..");
        dto.setEmail("admin@quyvera.com");
        dto.setStatus(UserStatus.NORMAL);
        UserVo user = userService.createUser(dto);
        System.out.println("用户创建成功:" + user);
    }
}
