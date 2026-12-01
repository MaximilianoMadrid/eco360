type Entorno = 'local' | 'aws';

export const appEnv = {

  // ==========================================
  // SELECTOR DE ENTORNO
  // ==========================================

  entorno: 'local' as Entorno,

  // ==========================================
  // AMAZON COGNITO
  // ==========================================

  userPoolId: 'us-east-1_IxZrBeOoF',

  userPoolClientId: '2n3j0lvgbeqfbclq12hn5bogff',

  cognitoDomain:
    'us-east-1ixzrbeoof.auth.us-east-1.amazoncognito.com',

  customScopes: [
    'rs-api-pedidos/pedidos-read',
    'rs-api-pedidos/pedidos-write',
    'rs-api-inventario/inventario-read',
    'rs-api-inventario/inventario-write',
  ],

  // ==========================================
  // CONFIGURACION AWS
  // ==========================================

  apiGatewayBaseUrl:
    'https://cw08s1ilad.execute-api.us-east-1.amazonaws.com/test',

  // ==========================================
  // CONFIGURACION LOCAL
  // ==========================================

  pedidosLocalBaseUrl: 'http://localhost:8888',

  inventarioLocalBaseUrl: 'http://localhost:8889',

  // ==========================================
  // ENDPOINTS DINAMICOS
  // ==========================================

  get pedidosEndpoint(): string {

    if (this.entorno === 'local') {
      return `${this.pedidosLocalBaseUrl}/api/pedidos`;
    }

    return `${this.apiGatewayBaseUrl}/api/pedidos`;
  },

  get inventarioEndpoint(): string {

    if (this.entorno === 'local') {
      return `${this.inventarioLocalBaseUrl}/api/inventario`;
    }

    return `${this.apiGatewayBaseUrl}/api/inventario`;
  },

  // ==========================================
  // REDIRECCION COGNITO
  // ==========================================

  redirectUrl: 'http://localhost:4200',

};