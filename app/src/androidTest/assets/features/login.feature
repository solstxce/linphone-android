# language: fr
Fonctionnalité: Connexion avec un compte existant

  Background:
  Etant donné que l’utilisateur vient de lancer l'app pour la première fois

  Scénario: Accorder les permissions
    Etant donné que toutes les permissions ne sont pas accordées
    Quand l’utilisateur clique sur le bouton "OK"
    Alors l'utilisateur est redirigé vers la page d'accueil

  # SIP tiers
  Scénario: Connexion via un compte SIP tiers mais je préfère créer un compte
    Etant donné que l’utilisateur est sur la vue de login
    Quand Je clique sur le bouton "J'ai un compte SIP tiers" depuis la vue login
    Alors Une vue m’informe que certaines fonctionnalités ne seront pas disponibles

    Quand Je clique sur "je préfère créer un compte"
    Alors Je suis redirigé vers la création de compte

  Scénario: Connexion via un compte SIP tiers
    Etant donné que l’utilisateur est sur la vue de login
    Quand Je clique sur le bouton "J'ai un compte SIP tiers" depuis la vue login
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

  # QR code
  Scénario: Connexion via QR code
    Etant donné que l’utilisateur est sur la vue de login
    Quand Je clique sur "Scanner un QR code"
    Alors La vue de scan de QR code s’ouvre

  # Compte linphone
  Scénario: Connexion via formulaire classique
    Etant donné que l’utilisateur est sur la vue de login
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