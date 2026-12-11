// Etiqueta de color según el tipo de ticket. Los colores están en styles.css.
const CLASES = {
  GENERAL: 'general',
  PREFERENCIAL: 'preferencial',
  CAMBIO_MONEDA: 'cambio',
}

export default function TipoBadge({ tipo, nombre }) {
  return <span className={`insignia ${CLASES[tipo]}`}>{nombre}</span>
}
