const fs = require('fs');
const path = require('path');

const apiUrl = process.env.API_URL || 'http://localhost:8080/api';
const file = path.join(__dirname, '..', 'src', 'environments', 'environment.prod.ts');
const contents = `export const environment = {
  production: true,
  apiUrl: '${apiUrl}',
};
`;

fs.writeFileSync(file, contents, 'utf8');
console.log('Set production apiUrl to', apiUrl);
