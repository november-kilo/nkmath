const BASE_URL = 'http://localhost:7070'

async function get(path) {
  const response = await fetch(`${BASE_URL}${path}`)
  if (!response.ok) {
    throw new Error(`${path} failed: ${response.status} ${response.statusText}`)
  }
  return response.json()
}

// spherical: { radius, theta, phi, dradius, dtheta, dphi } (theta/phi/dtheta/dphi in radians)
// returns: { position: {x,y,z}, velocity: {x,y,z} }
export function positionVelocityFromSpherical({ radius, theta, phi, dradius, dtheta, dphi }) {
  return get(
    `/position-velocity/from/spherical/radius/${radius}/theta/${theta}/phi/${phi}` +
    `/dradius/${dradius}/dtheta/${dtheta}/dphi/${dphi}`
  )
}

// positionVelocity: { px, py, pz, vx, vy, vz }
// returns: { coordinates: { radius, theta, phi }, radius, theta, phi } (theta/phi/rates in radians)
export function sphericalFromPositionVelocity({ px, py, pz, vx, vy, vz }) {
  return get(
    `/spherical/from/position-velocity/px/${px}/py/${py}/pz/${pz}/vx/${vx}/vy/${vy}/vz/${vz}`
  )
}