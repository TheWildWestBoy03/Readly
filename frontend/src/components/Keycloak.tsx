import Keycloak from 'keycloak-js'

const keycloak = new Keycloak({
    url: 'http://keycloak:8080/',
    realm: "readly-realm",
    clientId: "readly-client"
});

export default keycloak;
