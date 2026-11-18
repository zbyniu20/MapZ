package com.MapZ.app

// Serwer stoi za nginx z HTTPS (Let's Encrypt) i limitami zapytań; adres sslip.io wskazuje na IP serwera Oracle.
const val SERVER_URL = "https://141-144-192-22.sslip.io"

/** Plik z fotoradarami z OSM, odświeżany na serwerze codziennie (usługa mapz-cameras). */
const val CAMERAS_URL = "https://141-144-192-22.sslip.io/cameras.json"

/** Zdarzenia drogowe z NDW (Holandia), odświeżane na serwerze co 2 minuty (usługa mapz-ndw-update). */
const val NDW_URL = "https://141-144-192-22.sslip.io/ndw_hazards.json"