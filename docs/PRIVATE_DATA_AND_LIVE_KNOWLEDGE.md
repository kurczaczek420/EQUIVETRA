# EQUIVETRA — private data and live knowledge architecture

## Two independent data planes

### User-owned application data
- Android Room is the offline-first local database and the source of truth on the device.
- It stores only records explicitly created by the user: horse and rider profiles, training sessions, care records, observations and later nutrition and recovery logs.
- A fresh install stays empty. No sample horses, riders, health events or training records are seeded.
- The next infrastructure stage is a remote PostgreSQL database behind the EQUIVETRA API. It will support authenticated accounts, per-user tenant isolation, encrypted transport, access controls, backup and explicit opt-in synchronisation. It is not yet deployed or connected.
- Private records must not be sent to a web-search provider.

### External knowledge and internet research
- Public web research is a separate service, not a second copy of the user's personal database.
- POST /knowledge/search accepts a narrowly scoped query and returns source title, URL, excerpt, relevance score and provider-supplied publication date.
- The current adapter uses Tavily. Configure TAVILY_API_KEY on the backend host; never embed it in the Android APK or repository.
- If the key is absent, the API returns HTTP 503 rather than pretending to have searched.
- Search results are evidence candidates, not verified veterinary or training advice. Future synthesis must show sources, dates, uncertainty and conflicting findings.

## Planned knowledge domains
Veterinary and equine health; nutrition; welfare and behaviour; training and biomechanics; riding disciplines; competition rules; breeding and genetics; equipment and hoof care; equestrian research and current news.

## Data governance and safety
- Keep user records and public-source cache in separate schemas/storage namespaces.
- Add source provenance, retrieval timestamp, publication date (when available), content hash and licence/retention metadata before persisting retrieved material.
- Respect provider terms and source access restrictions.
- Never turn a search result into an automated diagnosis, medication instruction or treatment plan.
- Do not send personal records to providers without a clear user action and consent.

## Current implementation boundary
Implemented in this change: Tavily-backed search API adapter, strict request validation, safe missing-key behavior, Android INTERNET permission and API documentation. The Android UI does not yet call the search endpoint; backend PostgreSQL, account authentication, cloud sync, source cache, AI synthesis and user-facing research workspace remain future milestones.