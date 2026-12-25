package ynu.blog.entity;


import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * @Description: 关于我
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Table(name = "about")
@Entity
public class About {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private String nameEn;
	private String nameZh;
	private String value;
}
