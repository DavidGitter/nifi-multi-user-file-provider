package sjung;
import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;

@XmlAccessorType(XmlAccessType.FIELD)
public class User {
    private String name;
    private String password;
    
	public String getName() {
		return name;
	}
	
	public String getPassword() {
		return password;
	}
}