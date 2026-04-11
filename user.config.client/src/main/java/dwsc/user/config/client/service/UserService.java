package dwsc.user.config.client.service;

import dwsc.user.config.client.domain.User;
import dwsc.user.config.client.domain.Users;

public interface UserService {

	public Users getUsersFromDB();

	User getUserByUsername(String username);

	public boolean insertUser(User user);
}
