package sjung;
import jakarta.xml.bind.annotation.*;
import java.util.List;

@XmlRootElement(name = "users")
@XmlAccessorType(XmlAccessType.FIELD)
public class UserIdents {

	@XmlElement(name = "user")
    private List<User> users;
    
    public List<User> getUsers() {
		return users;
	}
}