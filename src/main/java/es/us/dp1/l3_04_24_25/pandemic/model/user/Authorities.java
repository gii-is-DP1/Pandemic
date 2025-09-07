package es.us.dp1.l3_04_24_25.pandemic.model.user;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import es.us.dp1.l3_04_24_25.pandemic.model.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "authorities")
public class Authorities extends BaseEntity {

//	@ManyToOne
//	@JoinColumn(name = "username")
//	User user;

//	@Enumerated(EnumType.STRING)
	@Column(length = 20)
	String authority;
    @JsonCreator
    public static Authorities fromString(String key) {
        Authorities auth = new Authorities();
        auth.setAuthority(key);
        return auth;
    }

    @JsonValue
    public String toValue() {
        return this.authority;
    }

}
