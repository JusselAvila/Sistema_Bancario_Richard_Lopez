import TipoBadge from './TipoBadge.jsx'

// Sección 2: el último ticket llamado y el botón para atender al siguiente
export default function TurnoActual({ ticket, onAtender }) {
  return (
    <section>
      <h2>2. Atender</h2>

      {/* key = número: al cambiar de ticket, React repite la animación */}
      <div className="actual" key={ticket ? ticket.numero : 'vacio'}>
        {ticket ? (
          <>
            <span className="numero">#{ticket.numero}</span>
            <TipoBadge tipo={ticket.tipo} nombre={ticket.nombre} />
          </>
        ) : (
          'Aún no se llamó a nadie'
        )}
      </div>

      <button className="grande" onClick={onAtender}>Atender siguiente</button>
    </section>
  )
}
