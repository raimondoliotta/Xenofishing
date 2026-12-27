# US-11 · Specie di zona e difficoltà progressiva

**Design US-11** · [Diagramma delle classi](US-11.svg) · [Sequenza di una cattura](US-11-sequenza.svg) · [Sorgente delle classi](US-11.puml) · [Sorgente della sequenza](US-11-sequenza.puml)

> As a player, I want each zone to have its own fixed set of species, harder to catch zone after zone, so that every zone feels new and more challenging.

La consegna usa la sigla US-11. Nel [backlog di riferimento](https://github.com/raimondoliotta/Xenofishing/blob/aa8aa41a9257128cad3cc328c353164d6d84cf44/Ufficiali/User%20Story) la stessa descrizione compare come US-09. I pesci rari, i boss e lo sblocco delle aree rimangono nelle rispettive storie.

## Cosa cambia per chi gioca

Ogni zona ospita quattro specie esclusive. Tutte possono abboccare a ogni lancio, comprese quelle già pescate. Tornando in una zona si ritrova lo stesso elenco. Con un lancio buono e il mare calmo, la linea rimane sul verde per circa 166 ms nella prima zona e 120 ms nell'ultima.

### Catalogo delle specie

La prima specie di ogni riga è già presente nel gioco. Mantenere il nome permette di recuperare le catture dei salvataggi precedenti.

| Zona | Specie esistente | Altre tre specie |
|---|---|---|
| Fossa delle Nebbie Sottomarine | Pesce lanterna | Ghiozzo di nebbia, Anguilla velata, Sogliola di bruma |
| Barriera di Cobalto | Persico di cobalto | Balestra corallino, Sarago di cristallo, Cavalluccio indaco |
| Oceano Fluorescente | Razza fluorescente | Triglia aurora, Murena al neon, Ago di luce |
| Grande Gola Blu | Abissale blu | Drago pelagico, Chimera di vetro, Vipera degli abissi |

### Parametri della barra di cattura

La barra è larga 300 pixel logici. La traversata è il percorso da un estremo all'altro. Le tre colonne del verde indicano la larghezza in pixel con il mare calmo.

| Zona | Traversata | Scarso | Buono | Ottimo | Tempo nel verde con lancio buono |
|---|---:|---:|---:|---:|---:|
| Fossa delle Nebbie | 640 ms | 54 | 78 | 102 | 166 ms |
| Barriera di Cobalto | 600 ms | 51 | 75 | 99 | 150 ms |
| Oceano Fluorescente | 560 ms | 48 | 72 | 96 | 134 ms |
| Grande Gola Blu | 520 ms | 45 | 69 | 93 | 120 ms |

Il tempo teorico nel verde per passaggio è la durata della traversata moltiplicata per la larghezza del verde e divisa per 300. La progressione si confronta a parità di qualità del lancio ed evento marino. Nell'ultima zona una marea riduce il verde di un lancio scarso a 27 px. Una tempesta riduce la traversata a 390 ms.

Restano invariati il lancio da 960 ms, l'attesa variabile, il verde che si sposta, i 3,2 secondi per tentativo e i tre centri su cinque. Il terzo centro conclude la cattura. Il terzo errore la rende impossibile. Dopo il successo un clic chiude il risultato e il successivo avvia la barra.

## Design e integrazione

- **Catalogo.** `partita.SpeciesCatalog.forZone(zone)` restituisce un elenco immutabile. `NewGameDirector` crea le quattro sezioni del Fishdex da questi dati. Le catture rimangono nella partita e i salvataggi continuano a identificare le specie per nome.
- **Estrazione.** `SpeciesSelector` sceglie una specie con probabilità uniforme nell'elenco della zona. Il generatore è sostituibile nei test. Un lancio valido provoca una sola estrazione. La pausa, un clic ignorato e i tentativi sul verde non cambiano la specie.
- **State e Strategy.** `FishingMinigame.cast(waitMs)` sceglie la specie e usa la firma `cast(species, waitMs)` della US-08. Quest'ultima rimane disponibile per un lancio esplicito, compresa la prova introduttiva. La qualità del lancio, il profilo `ZoneDifficulty` e l'evento `SeaEvent` determinano la stessa area valida per il disegno e per il clic.
- **Observer.** `FishingSession(Zone)` conosce la zona e gli iscritti. Pubblica un solo `CatchEvent` a esito confermato. La registrazione resta affidata a `FishdexRegistrationListener` tramite `GameFacade`. La Palafitta rimane esclusa dalla pesca.
- **Grafica.** `FishingScene` e `FishSprites` leggono le immagini tramite `FishingAssets`, dal JAR o dalla cartella asset. Le 16 celle di `asset/pesca/specie.png` coprono il catalogo. Il Fishdex conserva i nomi e le immagini nascoste fino alla cattura.
- **Prova indipendente.** In SoloPesca i pulsanti e i tasti 1–4 cambiano zona fra due lanci. La mappa si apre con M e il Fishdex con F. Il salvataggio di prova è temporaneo.

## Verifiche in Codice/src/test

| Suite | Controlli |
|---|---|
| ZoneFishingTestSuite | 16 specie, recupero dei salvataggi, estrazione, lanci espliciti, notifiche, cambi zona e tutte le combinazioni di profilo, qualità ed evento. |
| FishdexTestSuite | Progressi per zona e globali, specie nascoste, sprite distinti e immagine sulla lenza. |
| FishingTestSuite, AutoRegisterTestSuite, SeaEventTestSuite | Stati e tempi, notifica della prima cattura, maree e tempeste. |

Il conteggio iniziale del Fishdex passa da una a quattro specie per area. I test che verificano i totali vanno riferiti a 16 specie. I tempi specifici di una zona si leggono con `strikeSweepMs()`.
