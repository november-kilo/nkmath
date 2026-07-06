# nk's Math Methods

A small library for converting between spherical and cartesian position/velocity
vectors, exposed over a REST API, and visualized in an interactive 3D web UI.

We have made use of [SOFA](https://www.iausofa.org/) source code — ANSI C, Issue
2023-10-11 — and left comments where we used it. See [LICENSE_SOFA](LICENSE_SOFA)
for its license; the rest of this project is public domain ([LICENSE](LICENSE)).

## Modules

| Module          | Description                                                               |
|-----------------|---------------------------------------------------------------------------|
| `nkmath` (root) | Pure aggregator/parent POM — no source of its own.                        |
| `math`          | Core math library: spherical ⇄ cartesian position/velocity conversions.   |
| `web-api`       | Javalin REST API exposing the math library over HTTP.                     |
| `web-ui`        | Vite + Three.js frontend for entering vectors and visualizing them in 3D. |

## Building and running

### Backend

Build from the repo root:

```
mvn install
```

Then run `web-api`'s `App` (via IntelliJ, or `java` against the built
classpath). It starts a Javalin server on `http://localhost:7070` with CORS
enabled for any origin, so the dev frontend can call it directly.

### Frontend

```
cd web-ui
npm install
npm run dev
```

Opens the Vite dev server (default `http://localhost:5173`) and talks to the
backend at `http://localhost:7070`.

Unlike the raw API (see below), the UI takes `theta`/`phi` and their rates in
**degrees** for readability and converts to radians before calling the
backend; radius/position/velocity fields are unitless, matching the API.

## API

All endpoints are `GET` with values passed as path parameters.

| Endpoint                                                                                                                  | Returns                                 |
|---------------------------------------------------------------------------------------------------------------------------|-----------------------------------------|
| `/position/from/spherical/radius/{radius}/theta/{theta}/phi/{phi}`                                                        | Position vector                         |
| `/position-velocity/from/spherical/radius/{radius}/theta/{theta}/phi/{phi}/dradius/{dradius}/dtheta/{dtheta}/dphi/{dphi}` | Position + velocity vectors             |
| `/spherical/from/position/px/{px}/py/{py}/pz/{pz}`                                                                        | Spherical coordinates                   |
| `/spherical/from/position-velocity/px/{px}/py/{py}/pz/{pz}/vx/{vx}/vy/{vy}/vz/{vz}`                                       | Spherical coordinates + rates of change |

`theta`, `phi`, and their rates are in radians.
