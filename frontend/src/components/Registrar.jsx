// Sección 1: tres botones, uno por tipo de atención
export default function Registrar({ onRegistrar }) {
  return (
    <section>
      <h2>1. Registrar llegada</h2>
      <div className="botones">
        <button className="general" onClick={() => onRegistrar('GENERAL')}>General</button>
        <button className="preferencial" onClick={() => onRegistrar('PREFERENCIAL')}>Preferencial</button>
        <button className="cambio" onClick={() => onRegistrar('CAMBIO_MONEDA')}>Cambio de moneda</button>
      </div>
    </section>
  )
}
