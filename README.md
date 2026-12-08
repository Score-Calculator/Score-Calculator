# Score-Calculator
# Section Choix — Brady, Rohy, Fanantenana

## Rôle de la branché:

Permet au professeur de choisir la combinaison :
- **Mention** (ex. MISA, Physique, Gestion, Droit)
- **Niveau** (L1, L2, L3, M1, M2)
- **Semestre**
- **Matière**
avec une liste déroulante

Une fois la sélection validée, le professeur accède à la liste des étudiants correspondants et y saisit les notes.

## Fichiers de cette branche

| Fichier | Rôle |
|---|---|
| `Choix.java` | Servlet GET/POST — construction des listes, output vers les JSP|
| `boite_choix_test.jsp` | Prototype visuel de la boîte de sélection |
| `classe/Personne.java` | Ce qui est à propos des utilisateurs de base (id, name, password et mail) |
| `classe/Prof.java` | Hérite de Personne, ajoute la liste des mentions |
| `classe/Student.java` | Hérite de Personne, ajoute mention et niveau |
| `login_db.java` | Connecte le login à une base de donnée|

## Prototype

Prérequis : Tomcat 10.1 + OpenJDK 17.

```bash
# Depuis la racine du projet
mvn clean package
# Copier le WAR dans webapps/ de Tomcat, puis ouvrir :
# http://localhost:8080/score-calculator/Choix