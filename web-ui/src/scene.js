import * as THREE from 'three'
import { OrbitControls } from 'three/examples/jsm/controls/OrbitControls.js'

const TARGET_RADIUS = 6
const AXIS_LENGTH = 8
const VECTOR_COLORS = { position: 0xaa3bff, velocity: 0x2dd4bf }
const AXIS_LINE_COLORS = { x: 0xef4444, y: 0x22c55e, z: 0x3b82f6 }

// The backend's math convention is z-up (theta = azimuth in the xy-plane,
// phi = elevation from it); three.js is y-up. A plain (x,z,y) axis swap would
// mirror the scene (swapping two axes reverses handedness); rotate -90° about
// X instead so handedness — and theta's right-hand sense — is preserved.
function toThree({ x, y, z }) {
  return new THREE.Vector3(x, z, -y)
}

function axisLine(direction, color) {
  const points = [new THREE.Vector3(0, 0, 0), direction.clone().multiplyScalar(AXIS_LENGTH)]
  const geometry = new THREE.BufferGeometry().setFromPoints(points)
  const material = new THREE.LineBasicMaterial({ color })
  return new THREE.Line(geometry, material)
}

export function createScene(container) {
  const scene = new THREE.Scene()

  const camera = new THREE.PerspectiveCamera(50, 1, 0.1, 1000)
  camera.position.set(12, 9, 12)

  const renderer = new THREE.WebGLRenderer({ antialias: true, alpha: true })
  container.appendChild(renderer.domElement)

  const controls = new OrbitControls(camera, renderer.domElement)
  controls.enableDamping = true

  scene.add(new THREE.GridHelper(AXIS_LENGTH * 2, 20, 0x888888, 0x333333))
  scene.add(axisLine(toThree({ x: 1, y: 0, z: 0 }), AXIS_LINE_COLORS.x))
  scene.add(axisLine(toThree({ x: 0, y: 1, z: 0 }), AXIS_LINE_COLORS.y))
  scene.add(axisLine(toThree({ x: 0, y: 0, z: 1 }), AXIS_LINE_COLORS.z))

  function createArrow(color, headWidth) {
    return new THREE.ArrowHelper(
        new THREE.Vector3(1, 0, 0),
        new THREE.Vector3(0, 0, 0),
        0,
        color,
        undefined,
        headWidth
    )
  }

  const positionArrow = createArrow(VECTOR_COLORS.position, 0.3)
  const velocityArrow = createArrow(VECTOR_COLORS.velocity, 0.25)
  positionArrow.visible = false
  velocityArrow.visible = false
  scene.add(positionArrow, velocityArrow)

  function resize() {
    const { clientWidth, clientHeight } = container
    if (clientWidth === 0 || clientHeight === 0) return
    camera.aspect = clientWidth / clientHeight
    camera.updateProjectionMatrix()
    renderer.setSize(clientWidth, clientHeight)
  }
  new ResizeObserver(resize).observe(container)
  resize()

  function animate() {
    requestAnimationFrame(animate)
    controls.update()
    renderer.render(scene, camera)
  }
  animate()

  function setVectors({ position, velocity }) {
    const positionVec = toThree(position)
    const velocityVec = toThree(velocity)
    const positionMagnitude = positionVec.length()
    const velocityMagnitude = velocityVec.length()
    const scale = TARGET_RADIUS / Math.max(positionMagnitude, positionMagnitude + velocityMagnitude, 1e-9)

    const scaledPosition = positionVec.clone().multiplyScalar(scale)
    const scaledVelocity = velocityVec.clone().multiplyScalar(scale)

    positionArrow.visible = positionMagnitude > 0
    if (positionArrow.visible) {
      positionArrow.setDirection(scaledPosition.clone().normalize())
      positionArrow.setLength(scaledPosition.length(), Math.min(0.6, scaledPosition.length() * 0.2), 0.3)
    }

    velocityArrow.position.copy(scaledPosition)
    velocityArrow.visible = velocityMagnitude > 0
    if (velocityArrow.visible) {
      velocityArrow.setDirection(scaledVelocity.clone().normalize())
      velocityArrow.setLength(scaledVelocity.length(), Math.min(0.5, scaledVelocity.length() * 0.2), 0.25)
    }
  }

  return { setVectors }
}
