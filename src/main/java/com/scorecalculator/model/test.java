package classe;

import classe.Password;

public class TestPassword 
{

    public static void main(String[] args) 
    {

        String password = "test1234";

        String hash = Password.hashPassword(password);

        System.out.println("Hash : " + hash);

        boolean resultat = Password.checkPassword(password, hash);

        System.out.println("Résultat : " + resultat);
    }
}