// Aquí están TODAS las llamadas al servidor Java. Si cambia la API, solo se toca este archivo.

// Con "npm run dev" la página corre en el puerto 5173 y el servidor en el 8080.
// Ya compilada (en Render), la página la entrega el mismo servidor: no hace falta dirección.
const BASE = import.meta.env.DEV ? 'http://localhost:8080' : ''

async function pedir(metodo, ruta, cuerpo) {
  try {
    const opciones = { method: metodo }
    if (cuerpo) {
      opciones.headers = { 'Content-Type': 'application/json' }
      opciones.body = JSON.stringify(cuerpo)
    }
    const respuesta = await fetch(BASE + ruta, opciones)
    return { ok: respuesta.ok, datos: await respuesta.json() }
  } catch (error) {
    return {
      ok: false,
      datos: { mensaje: 'No se pudo conectar con el servidor. Si está en Render gratis, puede tardar hasta un minuto en despertar.' },
    }
  }
}

export const obtenerFila = () => pedir('GET', '/api/fila')
export const registrarTicket = (tipo) => pedir('POST', '/api/tickets', { tipo })
export const atenderSiguiente = () => pedir('POST', '/api/atender')
export const retirarTicket = (numero) => pedir('DELETE', `/api/tickets/${numero}`)
