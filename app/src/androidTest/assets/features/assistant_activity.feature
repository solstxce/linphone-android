# language: fr
Fonctionnalité: Création de compte

  Background:
    Etant donné que l’utilisateur vient de lancer l'app pour la première fois

  Scénario: Accorder les permissions
    Etant donné que toutes les permissions ne sont pas accordées
    Quand l’utilisateur clique sur le bouton "OK"
    Alors l'utilisateur est redirigé vers la page d'accueil

  Scénario: Créer un compte
    Etant donné que l’utilisateur est sur la vue de login
    Quand l’utilisateur clique sur le bouton "Créer un compte"
    Alors l'utilisateur est redirigé vers le formulaire d'inscription.

  #Tel#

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

  #MAIL#
  Scénario: Formulaire inscription par email
    Etant donné que l’utilisateur est sur la vue de login
    Quand l’utilisateur clique sur le bouton "Créer un compte"
    Quand l’utilisateur clique sur le bouton "subscribe.linphone.org"
    Alors l'utilisateur et redirigé sur son navigateur.

  #SIP tiers
  Scénario: Connexion via un compte SIP tiers
    Etant donné que l’utilisateur est sur la vue de login
    Quand Je clique sur le bouton "J'ai un compte SIP tiers" depuis la vue login
    Alors Une vue m’informe que certaines fonctionnalités ne seront pas disponibles

    Quand Je clique sur "je préfère créer un compte"
    Alors Je suis redirigé vers la création de compte

    Quand Je clique sur la flèche en haut à gauche
    Et Je clique de nouveau sur "J'ai un compte SIP tiers"
    Et Je clique sur "J’ai compris"
    Alors La vue de connexion avec un compte SIP tiers est affichée
    Et Le bouton connexion est désactivé tant que tous les champs obligatoires ne sont pas remplis

    Quand Je saisis un username "dummy_account"
    Et Je saisis un mot de passe "invalid"
    Et Je saisis un nom de domaine "sip.linphone.org"
    Et Je clique sur connexion
    Alors un dialogue apparait "opération en cours, merci de patienter..."
    Et Un message indique "Erreur durant la connexion"

    Quand Je saisis un username "dummy_account"
    Et Je saisis un mot de passe "3V3ee@dummy!"
    Et Je saisis un nom de domaine "sip.linphone.org"
    Et Je clique sur connexion
    Alors On sort de l'assistant

  #QRcode
  Scénario: Connexion via QR code
    Quand Je clique sur "Scanner un QR code"
    Alors La vue de scan de QR code s’ouvre

  #compte linphone
  Scénario: Connexion via formulaire classique
    Quand Je clique sur "Connexion" sans saisir de username ni mot de passe
    Alors Le bouton "connexion" est grisé.

    Quand Je saisis une adresse SIP "dummy_account_2"
    Et Je saisis un mot de passe "invalid"
    Et Je clique sur "Connexion"
    Alors Un toast indique "Mauvais nom d'utilisateur ou mot de passe"

    Quand Je saisis une adresse SIP "dummy_account_2"
    Et Je saisis un mot de passe "3V3ee@dummy!"
    Et Je clique sur "Connexion"
    Alors On sort de l'assistant
