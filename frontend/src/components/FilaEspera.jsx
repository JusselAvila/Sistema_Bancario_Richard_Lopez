import { useState } from 'react'
import TipoBadge from './TipoBadge.jsx'

// Sección 3: la fila de espera y cómo retirar un ticket
export default function FilaEspera({ fila, onRetirar }) {
  const [numero, setNumero] = useState('')

  function enviar(evento) {
    evento.preventDefault() // evita que el formulario recargue la página
    onRetirar(numero)
    setNumero('')
  }

  return (
    <section>
      <h2>3. Fila de espera</h2>
      <p className="ayuda">Aparecen en el orden en que serán atendidos.</p>

      {fila.length === 0 ? (
        <p className="vacia">No hay tickets en espera</p>
      ) : (
        <ol className="fila">
          {fila.map((t) => (
            <li key={t.numero}>
              <span className="posicion">{t.posicion}°</span>
              <span className="numero-fila">#{t.numero}</span>
              <TipoBadge tipo={t.tipo} nombre={t.nombre} />
              <button className="quitar" onClick={() => onRetirar(t.numero)}>Retirar</button>
            </li>
          ))}
        </ol>
      )}

      <form className="retirar" onSubmit={enviar}>
        <input
          type="number"
          min="1"
          required
          placeholder="N.º de ticket a retirar"
          value={numero}
          onChange={(e) => setNumero(e.target.value)}
        />
        <button type="submit" className="rojo">Retirar</button>
      </form>
    </section>
  )
}
