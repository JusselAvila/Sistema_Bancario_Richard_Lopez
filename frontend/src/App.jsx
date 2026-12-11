import { useState, useEffect } from 'react'
import { obtenerFila, registrarTicket, atenderSiguiente, retirarTicket } from './api.js'
import Registrar from './components/Registrar.jsx'
import TurnoActual from './components/TurnoActual.jsx'
import FilaEspera from './components/FilaEspera.jsx'

export default function App() {
  const [fila, setFila] = useState([])       // tickets en espera
  const [actual, setActual] = useState(null) // último ticket atendido
  const [mensaje, setMensaje] = useState(null) // { ok: true/false, texto: '...' }

  // Pide al servidor la fila y el turno actual
  async function cargar() {
    const r = await obtenerFila()
    if (r.ok) {
      setFila(r.datos.fila)
      setActual(r.datos.actual)
    }
  }

  // Al abrir la página, y luego cada 2 segundos (así ves lo que hacen otros)
  useEffect(() => {
    cargar()
    const id = setInterval(cargar, 2000)
    return () => clearInterval(id)
  }, [])

  async function registrar(tipo) {
    const r = await registrarTicket(tipo)
    if (r.ok) {
      setMensaje({ ok: true, texto: `Registrado Ticket #${r.datos.numero} - ${r.datos.nombre}` })
    } else {
      setMensaje({ ok: false, texto: r.datos.mensaje })
    }
    cargar()
  }

  async function atender() {
    const r = await atenderSiguiente()
    setMensaje({ ok: r.ok && r.datos.ticket !== null, texto: r.datos.mensaje })
    cargar()
  }

  async function retirar(numero) {
    const r = await retirarTicket(numero)
    setMensaje({ ok: r.ok, texto: r.datos.mensaje })
    cargar()
  }

  return (
    <main>
      <h1>Turnos del banco</h1>

      {mensaje && <p className={mensaje.ok ? 'mensaje ok' : 'mensaje error'}>{mensaje.texto}</p>}

      <Registrar onRegistrar={registrar} />
      <TurnoActual ticket={actual} onAtender={atender} />
      <FilaEspera fila={fila} onRetirar={retirar} />
    </main>
  )
}
