package sparkshop.service.validate.admin.user;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import java.io.Serial;
import java.io.Serializable;

@Data
@Schema(title = "用户标签校验")
public class UserLabelAddValidate implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @NotEmpty(message = "用户标签不能为空")
    @Length(min = 2, max = 20, message = "用户标签必须在2~20个字符内")
    @Schema(title = "用户标签")
    private String name;
}
