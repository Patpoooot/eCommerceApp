package features.userAuth;


public abstract class User {

    private static int userCounter = 0;
    private int userID;
    private String userName;
    private String userPassword;
    private int userAccessLevel; // 0 if customer , 1 if admin (used to check if an instance is a customer or an
                                 // admin to allow OR deny certain permission :D )

    User(String userName, String userPassword, int userAccessLevel) {
        this.userAccessLevel = userAccessLevel;
        userID = User.userCounter;
        User.userCounter++;
        this.userPassword = userPassword;
        this.userName = userName;
    }

    // getters
    public int getUserID() {
        return userID;
    }

    public String getUserName() {
        return userName;
    }

    public String getUserPassword() {
        return userPassword;
    }

    public int getUserAccessLevel() {
        return userAccessLevel;
    }

    // setters

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public void setUserPassword(String userPassword) {
        this.userPassword = userPassword;
    }

    public void setUserAccessLevel(int userAccessLevel) {
        this.userAccessLevel = userAccessLevel;
    }

    public String toString() {
        System.out.println("ID: " + userID);
        System.out.println("Username: " + userName);
        System.out.println("Password: " + userPassword);
        System.out.println("Accesslevel: " + userAccessLevel);
        return "";
    }

}
