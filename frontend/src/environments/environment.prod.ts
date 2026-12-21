export const environment = {
  production: true,
  // En production l'interface et l'API sont servies derrière le même domaine (reverse proxy nginx -> /api)
  apiUrl: '/api',
  appVersion: 'prod',
  // Réserve R08 : aucun raccourci de connexion ni mot de passe dans la version publiée
  demoAccounts: false,
  demoPassword: '',
};
