# language: fr
Fonctionnalité: Création de compte

  Background:
  Etant donné que l’utilisateur vient de lancer l'app pour la première fois

  Scénario: Créer un compte
    Etant donné que l’utilisateur est sur la vue de login
    Quand l’utilisateur clique sur le bouton "Créer un compte"
    Alors l'utilisateur est redirigé vers le formulaire d'inscription.

  Scénario: Bouton "Créer" inactif sans champs remplis
    Etant donné que l’utilisateur clique sur le bouton "S'inscrire"
    Quand l’utilisateur clique sur "Créer" sans remplir les champs
    Alors le bouton "Créer" est grisé et non cliquable

  Plan du Scénario: Validation des champs lors de la création de compte par téléphone
    Etant donné que l’utilisateur clique sur le bouton "S'inscrire"
    Quand l’utilisateur saisit "<Nom utilisateur>" dans le champ Nom utilisateur
    Et saisit "<Indicatif international>" dans le champ Numéro de téléphone
    Et saisit "<Numéro de téléphone>" dans le champ Numéro de téléphone
    Et saisit "<Password>" dans le champ mot de passe
    Et clique sur "Créer"
    Alors "<expectedResult>"

    Exemples:
      | Nom utilisateur | Numéro de téléphone | Indicatif international | Password     | expectedResult                                        |
      | TestAccount666     | 0600000000          | +33                      | azertyiop123 | No uppercase letters are allowed. (and 1 more error)                     |
      | testaccoun/t    | 0600000000          | +33                      | azertyiop123 | The pseudo should be a valid SIP username                    |
      | testaccount     | 0600000000          | +33                      | azertyiop123 | Le nom d'utilisateur est déjà pris |
      | unused_account     | 0600000000          | +33                      | azertyiop123 | L'utilisateur est redirigé vers la validation par SMS |

  Scénario: Validation du numéro de téléphone avec code
    Etant donné que l’utilisateur est sur la vue de validation du phone number
    Quand l’utilisateur saisit "1111" comme code
    Alors l'utilisateur n'est pas redirigé vers l'application.

  Scénario: Création de compte validée
    Etant donné que l’utilisateur est sur la vue de validation du phone number
    Quand l’utilisateur saisit le code reçu par SMS
    Alors l'utilisateur est redirigé vers l'application sur la vue Appels

  Scénario: Formulaire inscription par email
    Etant donné que l’utilisateur est sur la vue de login
    Quand l’utilisateur clique sur le bouton "Créer un compte"
    Quand l’utilisateur clique sur le bouton "subscribe.linphone.org"
    Alors l'utilisateur et redirigé sur son navigateur.