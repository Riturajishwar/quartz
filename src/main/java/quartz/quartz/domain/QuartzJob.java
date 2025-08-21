package quartz.quartz.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;
import quartz.quartz.dto.ApiConfig;
import quartz.quartz.utils.ApiConfigConverter;

@Data
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
@Table(name="quartz_job")
@JsonIgnoreProperties(ignoreUnknown = true)
public class QuartzJob {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	private String name;
	private String expression;
	private String description;

	@Convert(converter = ApiConfigConverter.class)
	@Column(columnDefinition = "TEXT")
	private ApiConfig apiConfig;
}