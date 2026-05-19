# Red Flag Advisor

App Android privata per un gruppo ristretto: loggare, recensire e cercare persone con cui si è usciti.

## Setup

1. Copia `local.properties.example` in `local.properties` e inserisci:
   - `SUPABASE_URL`
   - `SUPABASE_ANON_KEY`

2. Esegui la migration SQL in `supabase/migrations/20260519000000_initial_schema.sql` sul progetto Supabase (tabelle prefissate `rfa_`). Se avevi già applicato la versione precedente, esegui prima `20260519000001_drop_legacy_tables.sql`.

3. Bootstrap manuale del primo admin: vedi `docs/bootstrap-first-admin.sql`.

4. Apri il progetto in Android Studio e avvia su emulatore/dispositivo (minSdk 26).

## Deep link invito

```
redflagadvisor://invite/{token}
```

## Stack

- Kotlin + Jetpack Compose
- MVVM + Repository
- Supabase (Auth, PostgreSQL, RLS)
