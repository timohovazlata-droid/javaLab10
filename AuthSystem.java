import java.util.Scanner;

class AuthSystem {

    static String[] usernames = new String[15];
    static String[] passwords = new String[15];
    static int userCount = 0;

    static String[] forbiddenWords = new String[20];
    static int forbiddenCount = 5;

    public static void main(String[] args) {

        forbiddenWords[0] = "admin";
        forbiddenWords[1] = "pass";
        forbiddenWords[2] = "password";
        forbiddenWords[3] = "qwerty";
        forbiddenWords[4] = "ytrewq";

        Scanner scanner = new Scanner(System.in);

        while (true) {

            System.out.println("\nМЕНЮ");
            System.out.println("Кількість користувачів у системі: " + userCount);
            System.out.println("1 - Додати користувача");
            System.out.println("2 - Видалити користувача");
            System.out.println("3 - Аутентифікація користувача");
            System.out.println("4 - Додати заборонене слово");
            System.out.println("5 - Вихід");

            int choice;

            try {

                String input = scanner.nextLine();
                choice = Integer.parseInt(input);

            } catch (NumberFormatException e) {

                System.out.println("Помилка: потрібно ввести число пункту меню.");
                continue;

            }

            try {

                switch (choice) {

                    case 1:
                        addUser(scanner);
                        break;

                    case 2:
                        deleteUser(scanner);
                        break;

                    case 3:
                        authenticateUser(scanner);
                        break;

                    case 4:
                        addForbiddenWord(scanner);
                        break;

                    case 5:
                        System.out.println("Завершення роботи програми.");
                        return;

                    default:
                        System.out.println("Невірний пункт меню");
                }

            } catch (UserLimitException e) {
                System.out.println(e.getMessage());
            } catch (InvalidUsernameException e) {
                System.out.println(e.getMessage());
            } catch (InvalidPasswordException e) {
                System.out.println(e.getMessage());
            } catch (UserNotFoundException e) {
                System.out.println(e.getMessage());
            } catch (AuthenticationException e) {
                System.out.println(e.getMessage());
            }

        }

    }

    static void addUser(Scanner scanner)
            throws UserLimitException, InvalidUsernameException, InvalidPasswordException {

        if (userCount >= 15) {
            throw new UserLimitException("Неможливо додати більше користувачів (максимум 15)");
        }

        System.out.println("Введіть ім'я користувача:");
        String username = scanner.nextLine();

        validateUsername(username);

        for (int i = 0; i < userCount; i++) {

            if (usernames[i].equals(username)) {
                throw new InvalidUsernameException("Користувач з таким ім'ям вже існує");
            }

        }

        System.out.println("Введіть пароль:");
        String password = scanner.nextLine();

        validatePassword(password);

        usernames[userCount] = username;
        passwords[userCount] = password;

        userCount++;

        System.out.println("Користувача успішно додано");
    }

    static void deleteUser(Scanner scanner) throws UserNotFoundException {

        System.out.println("Введіть ім'я користувача для видалення:");
        String name = scanner.nextLine();

        for (int i = 0; i < userCount; i++) {

            if (usernames[i].equals(name)) {

                usernames[i] = usernames[userCount - 1];
                passwords[i] = passwords[userCount - 1];

                usernames[userCount - 1] = null;
                passwords[userCount - 1] = null;

                userCount--;

                System.out.println("Користувача видалено");
                return;
            }

        }

        throw new UserNotFoundException("Користувача не знайдено");

    }

    static void authenticateUser(Scanner scanner) throws AuthenticationException {

        System.out.println("Введіть ім'я користувача:");
        String name = scanner.nextLine();

        System.out.println("Введіть пароль:");
        String pass = scanner.nextLine();

        for (int i = 0; i < userCount; i++) {

            if (usernames[i].equals(name) && passwords[i].equals(pass)) {
                System.out.println("Користувача успішно аутентифіковано");
                return;
            }

        }

        throw new AuthenticationException("Невірне ім'я користувача або пароль");

    }

    static void addForbiddenWord(Scanner scanner) {

        if (forbiddenCount >= forbiddenWords.length) {
            System.out.println("Неможливо додати більше заборонених слів");
            return;
        }

        System.out.println("Введіть заборонене слово:");
        String word = scanner.nextLine();

        for (int i = 0; i < forbiddenCount; i++) {

            if (forbiddenWords[i].equals(word)) {
                System.out.println("Таке слово вже є у списку");
                return;
            }

        }

        forbiddenWords[forbiddenCount] = word;
        forbiddenCount++;

        System.out.println("Слово додано до списку заборонених");
    }

    static void validateUsername(String username) throws InvalidUsernameException {

        if (username.length() < 5) {
            throw new InvalidUsernameException("Ім'я користувача має містити щонайменше 5 символів");
        }

        for (int i = 0; i < username.length(); i++) {

            if (username.charAt(i) == ' ') {
                throw new InvalidUsernameException("Ім'я користувача не може містити пробіли");
            }

        }

    }

    static void validatePassword(String password) throws InvalidPasswordException {

        if (password.length() < 10) {
            throw new InvalidPasswordException("Пароль має містити щонайменше 10 символів");
        }

        int digitCount = 0;
        boolean hasSpecial = false;

        for (int i = 0; i < password.length(); i++) {

            char c = password.charAt(i);

            if (c == ' ') {
                throw new InvalidPasswordException("Пароль не може містити пробіли");
            }

            if (c < 33 || c > 126) {
                throw new InvalidPasswordException(
                        "Пароль може містити лише латинські символи, цифри та спеціальні символи");
            }

            if (c >= '0' && c <= '9') {
                digitCount++;
            }

            if (!(c >= 'A' && c <= 'Z')
                    && !(c >= 'a' && c <= 'z')
                    && !(c >= '0' && c <= '9')) {

                hasSpecial = true;
            }

        }

        if (digitCount < 3) {
            throw new InvalidPasswordException("Пароль має містити щонайменше 3 цифри");
        }

        if (!hasSpecial) {
            throw new InvalidPasswordException("Пароль має містити хоча б один спеціальний символ");
        }

        for (int i = 0; i < forbiddenCount; i++) {

            if (password.contains(forbiddenWords[i])) {
                throw new InvalidPasswordException(
                        "Пароль містить заборонене слово: " + forbiddenWords[i]);
            }

        }

    }

}

class UserLimitException extends Exception {
    UserLimitException(String message) {
        super(message);
    }
}

class InvalidUsernameException extends Exception {
    InvalidUsernameException(String message) {
        super(message);
    }
}

class InvalidPasswordException extends Exception {
    InvalidPasswordException(String message) {
        super(message);
    }
}

class UserNotFoundException extends Exception {
    UserNotFoundException(String message) {
        super(message);
    }
}

class AuthenticationException extends Exception {
    AuthenticationException(String message) {
        super(message);
    }
}