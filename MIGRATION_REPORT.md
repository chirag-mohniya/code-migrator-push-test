# Migration report: bookings-api

Python, FastAPI to Java, Spring Boot. **Every recorded check matches.**

> This run used answers written in advance, not an AI. It shows that the pipeline works, not how good the AI is.

| | |
|---|---|
| New application builds and starts | Yes |
| Checks that match, seen by the AI | 49 of 49 |
| Checks that match, held back from the AI | 12 of 12 |
| Not tested | 0 |
| Build repairs | 2 |
| Behaviour repair rounds | 1 |
| AI cost | $0.00 of a $20.00 limit, 11 calls, replay |

## Needs your attention

- Existing databases: Flyway creates the tables on an empty database. To reuse the current one, set a Flyway baseline first.

## How it was checked

The same requests were sent to both applications, each time starting from the same data. The original's answers were recorded twice before any code was generated. Ids may be numbered differently and times may differ, but must be used and written in the same way. The content type is not compared when an answer has no body.

For 422 validation errors we compare the status and which fields failed (`loc`). The wording and error codes come from Pydantic, so they are not compared.

These checks cover the requests listed in `run.json`. They don't prove that every possible request matches.

## AI calls

| Step | Input tokens | From cache | Output tokens | Cost | Seconds | Problem |
|---|---|---|---|---|---|---|
| write checks | 0 | 0 | 0 | $0.000 | 0.0 |  |
| plan | 0 | 0 | 0 | $0.000 | 0.0 |  |
| translate: Tables and shared classes | 0 | 0 | 0 | $0.000 | 0.0 |  |
| translate: Pricing | 0 | 0 | 0 | $0.000 | 0.0 |  |
| translate: Rooms | 0 | 0 | 0 | $0.000 | 0.0 |  |
| translate: Guests | 0 | 0 | 0 | $0.000 | 0.0 | it was cut off because it was too long |
| translate: Guests | 0 | 0 | 0 | $0.000 | 0.0 |  |
| repair build: Guests | 0 | 0 | 0 | $0.000 | 0.0 |  |
| translate: Bookings | 0 | 0 | 0 | $0.000 | 0.0 |  |
| translate: Reports and health | 0 | 0 | 0 | $0.000 | 0.0 |  |
| repair behaviour 1 | 0 | 0 | 0 | $0.000 | 0.0 |  |
