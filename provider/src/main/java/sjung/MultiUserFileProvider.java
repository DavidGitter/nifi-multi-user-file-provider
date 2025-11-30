package sjung;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.apache.nifi.authentication.AuthenticationResponse;
import org.apache.nifi.authentication.LoginCredentials;
import org.apache.nifi.authentication.LoginIdentityProvider;
import org.apache.nifi.authentication.LoginIdentityProviderConfigurationContext;
import org.apache.nifi.authentication.LoginIdentityProviderInitializationContext;
import org.apache.nifi.authentication.exception.IdentityAccessException;
import org.apache.nifi.authentication.exception.InvalidLoginCredentialsException;
import org.apache.nifi.authentication.exception.ProviderCreationException;
import org.apache.nifi.authentication.exception.ProviderDestructionException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import jakarta.xml.bind.Unmarshaller;
import java.io.File;

public class MultiUserFileProvider implements LoginIdentityProvider {
	
	private String usersFilePath;
	private UserIdents userIdents;
	private Long authExpirationMs;
	
	private static final Logger logger = LoggerFactory.getLogger(MultiUserFileProvider.class);
	
    /**
     * Authenticates the specified login credentials.
     *
     * @param credentials the credentials
     * @return The authentication response
     * @throws InvalidLoginCredentialsException The login credentials were invalid
     * @throws IdentityAccessException Unable to register the user due to an issue accessing the underlying storage
     */
    public AuthenticationResponse authenticate(LoginCredentials credentials) throws InvalidLoginCredentialsException, IdentityAccessException{

	    	String username = credentials.getUsername();
			String passwordSHA265Hex = DigestUtils.sha256Hex(credentials.getPassword()).toLowerCase();
			
			User user = userIdents.getUsers().stream()
		        .filter(u -> u.getName().equals(username))
		        .findFirst()
		        .orElse(null);
			
			if(user == null) {
				logger.warn((String.format("Could not find user %s in file %s.", username, usersFilePath)));
				throw new InvalidLoginCredentialsException("Invalid credentials entered.");
			}
			
			if(!user.getPassword().toLowerCase().equals(passwordSHA265Hex)) {
				logger.warn(String.format("Invalid password entered for user %s.", username));
				throw new InvalidLoginCredentialsException("Invalid credentials entered.");
			}
				
	    	return new AuthenticationResponse(username, username, authExpirationMs, getClass().getSimpleName());
	}
    
    /**
     * Read users from file
     * @throws JAXBException 
     */
    private UserIdents readUsersFromFile(String filePath) throws JAXBException{
    	JAXBContext context = JAXBContext.newInstance(UserIdents.class);
        Unmarshaller unmarshaller = context.createUnmarshaller();
        UserIdents users = (UserIdents) unmarshaller.unmarshal(new File(filePath));
        return users;
    }

    /**
     * Called immediately after instance creation for implementers to perform additional setup
     *
     * @param initializationContext in which to initialize
     * @throws ProviderCreationException Unable to initialize
     */
    public void initialize(LoginIdentityProviderInitializationContext initializationContext) throws ProviderCreationException {
    }

    /**
     * Called to configure the AuthorityProvider.
     *
     * @param configurationContext at the time of configuration
     * @throws ProviderCreationException for any issues configuring the provider
     */
    public void onConfigured(LoginIdentityProviderConfigurationContext configurationContext) throws ProviderCreationException {
    	usersFilePath = configurationContext.getProperty("Users Identity File");
		if (usersFilePath == null)
			throw new ProviderCreationException("Missing required property \"Users Identity File\".");
		try {
			userIdents = readUsersFromFile(usersFilePath);
			if (userIdents.getUsers() == null)
				throw new JAXBException("Could not parse the users file.");
		} catch (JAXBException e) {
			throw new ProviderCreationException(String.format("Couldnt open file %s to read user identitys.", usersFilePath));
		}

		authExpirationMs = Long.parseLong(configurationContext.getProperty("Authentication Expiration Ms"));
		if (authExpirationMs == null)
			throw new ProviderCreationException("Missing required property \"Authentication Expiration Ms\".");
    }

    /**
     * Called immediately before instance destruction for implementers to release resources.
     *
     * @throws ProviderDestructionException If pre-destruction fails.
     */
    public void preDestruction(){
    }
}