package itmo.is.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

@Getter
@AllArgsConstructor
@NoArgsConstructor
public class OrganizationFilterResponse {
    private List<OrganizationResponse> content;
    private long totalElements;
    private int totalPages;
    private int number;
    private int size;
}
