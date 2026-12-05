package features.userAuth;

public class Admin extends User {
    private String worksOnCategory;

    public Admin(String userName, String userPassword, int userAccessLevel, String category) {
        super(userName, userPassword, userAccessLevel);
        worksOnCategory = category;
    }
}
