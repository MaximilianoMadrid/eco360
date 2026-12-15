type Entorno = 'local' | 'aws';

export const appEnv = {

  // ==========================================
  // SELECTOR DE ENTORNO
  // ==========================================

  entorno: 'aws' as Entorno,

  // ==========================================
  // AMAZON COGNITO
  // ==========================================

  userPoolId: 'us-east-1_ZbdecCMVm',

  userPoolClientId: '3rvtg66jlkca591u388mcenbbn',

  cognitoDomain:
    'us-east-1zbdeccmvm.auth.us-east-1.amazoncognito.com',

  customScopes: [
    'rs-api-pedidos/pedidos-read',
    'rs-api-pedidos/pedidos-write',
    'rs-api-inventario/inventario-read',
    'rs-api-inventario/inventario-write',
  ],

  // ==========================================
  // CONFIGURACION AWS
  // ==========================================

apiGatewayBaseUrl: 'https://7z8h6wcpfk.execute-api.us-east-1.amazonaws.com/test',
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