# Security Policy

## Reporting a vulnerability
Do not publish secrets, access tokens, personal data, or exploitable vulnerability details in public issues. Report suspected security problems privately to the repository owner through GitHub's private vulnerability reporting feature when available.

## Current project limitations
- The Android MVP stores profile and journal data locally on the device.
- There is no account system, cloud synchronization, or production authentication yet.
- Do not commit API keys, passwords, signing keys, private certificates, or personal/medical records.
- Do not use real sensitive horse or rider records in public test fixtures.
- Health-related content is informational and must not be presented as a veterinary diagnosis.

## Before production
Implement encrypted transport, secure secret storage, authentication and authorization, server-side input validation, backup/deletion controls, audit logging, dependency scanning, and a documented privacy policy. Complete a security review before storing sensitive personal or veterinary data.
