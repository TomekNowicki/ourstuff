package pollub.labs.ourstuff.domain;

import lombok.*;
import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ItemFDO  {

    private String label;
    private String ownerName;
    private Instant since;
    private ItemStatus status;
    private String details;
    private Byte maxDays;
    private byte[] photo;
}