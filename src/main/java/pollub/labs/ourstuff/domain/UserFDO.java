package pollub.labs.ourstuff.domain;

import lombok.*;
import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserFDO {

    private String name;
    private Instant since;
    private String email;
    private String phone;
    private String password;
    private String info;
    private byte[] photo;
}