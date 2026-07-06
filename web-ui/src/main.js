
import './style.css'
import { createScene } from './scene.js'
import { positionVelocityFromSpherical, sphericalFromPositionVelocity } from './api.js'

const toRad = (deg) => (deg * Math.PI) / 180
const toDeg = (rad) => (rad * 180) / Math.PI

const scene = createScene(document.querySelector('#scene-container'))
const resultEl = document.querySelector('#result')

function formValues(form) {
  const values = {}
  for (const input of form.elements) {
    if (input.name) {
      values[input.name] = Number(input.value)
    }
  }
  return values
}

function getResultToShow(rows) {
  return rows.map(([label, value]) => `<dt>${label}</dt><dd>${value.toFixed(4)}</dd>`).join('')
}

function showResult(rows) {
  resultEl.innerHTML = getResultToShow(rows)
  resultEl.hidden = false
}

function getErrorToShow(message) {
  return `<dd class="error">${message}</dd>`
}

function showError(message) {
  resultEl.innerHTML = getErrorToShow(message)
  resultEl.hidden = false
}

async function handleSpherical(event) {
  event.preventDefault()
  const { radius, theta, phi, dradius, dtheta, dphi } = formValues(event.target)
  try {
    const { position, velocity } = await positionVelocityFromSpherical({
      radius, theta: toRad(theta), phi: toRad(phi),
      dradius, dtheta: toRad(dtheta), dphi: toRad(dphi),
    })
    scene.setVectors({ position, velocity })
    showResult([
      ['position x', position.x], ['position y', position.y], ['position z', position.z],
      ['velocity x', velocity.x], ['velocity y', velocity.y], ['velocity z', velocity.z],
    ])
  } catch (error) {
    showError(error.message)
  }
}

async function handleCartesian(event) {
  event.preventDefault()
  const { px, py, pz, vx, vy, vz } = formValues(event.target)
  try {
    const { coordinates, radius, theta, phi } = await sphericalFromPositionVelocity({ px, py, pz, vx, vy, vz })
    scene.setVectors({ position: { x: px, y: py, z: pz }, velocity: { x: vx, y: vy, z: vz } })
    showResult([
      ['radius', coordinates.radius], ['theta (deg)', toDeg(coordinates.theta)], ['phi (deg)', toDeg(coordinates.phi)],
      ['radius (?/s)', radius], ['theta (deg/s)', toDeg(theta)], ['phi (deg/s)', toDeg(phi)],
    ])
  } catch (error) {
    showError(error.message)
  }
}

document.querySelector('#spherical-form').addEventListener('submit', handleSpherical)
document.querySelector('#cartesian-form').addEventListener('submit', handleCartesian)

for (const tab of document.querySelectorAll('.tab')) {
  tab.addEventListener('click', () => {
    const mode = tab.dataset.mode
    console.log(`Switching to ${mode} mode`)
    for (const t of document.querySelectorAll('.tab')) {
      t.setAttribute('aria-selected', String(t === tab))
    }
    for (const form of document.querySelectorAll('.vector-form')) {
      console.log(`  ${form.dataset.mode} mode: ${form.hidden}`)
      form.style.display = form.dataset.mode === mode ? 'block' : 'none'
    }
    resultEl.hidden = true
  })
}
