public class ArbolTickets {
    private static class NodoArbol {
        private Ticket ticket;
        private NodoArbol left;
        private NodoArbol right;
        private int altura = 1;

        private NodoArbol(Ticket ticket) {
            this.ticket = ticket;
        }
    }

    private NodoArbol raiz;

    public void insertar(Ticket ticket) {
        raiz = insertar(raiz, ticket);
    }

    public Ticket buscar(int numero) {
        NodoArbol actual = raiz;
        while (actual != null) {
            int numeroActual = actual.ticket.getNumero();
            if (numero == numeroActual) {
                return actual.ticket;
            }
            actual = numero < numeroActual ? actual.left : actual.right;
        }
        return null;
    }

    public void eliminar(int numero) {
        raiz = eliminar(raiz, numero);
    }

    public String listarEnOrden() {
        StringBuilder fila = new StringBuilder();
        recorrerEnOrden(raiz, fila);
        return fila.toString();
    }

    private NodoArbol insertar(NodoArbol nodo, Ticket ticket) {
        if (nodo == null) {
            return new NodoArbol(ticket);
        }
        if (ticket.getNumero() < nodo.ticket.getNumero()) {
            nodo.left = insertar(nodo.left, ticket);
        } else if (ticket.getNumero() > nodo.ticket.getNumero()) {
            nodo.right = insertar(nodo.right, ticket);
        }
        return balancear(nodo);
    }

    private NodoArbol eliminar(NodoArbol nodo, int numero) {
        if (nodo == null) {
            return null;
        }
        if (numero < nodo.ticket.getNumero()) {
            nodo.left = eliminar(nodo.left, numero);
        } else if (numero > nodo.ticket.getNumero()) {
            nodo.right = eliminar(nodo.right, numero);
        } else {
            if (nodo.left == null) {
                return nodo.right;
            }
            if (nodo.right == null) {
                return nodo.left;
            }
            NodoArbol sucesor = nodo.right;
            while (sucesor.left != null) {
                sucesor = sucesor.left;
            }
            nodo.ticket = sucesor.ticket;
            nodo.right = eliminar(nodo.right, sucesor.ticket.getNumero());
        }
        return balancear(nodo);
    }

    private void recorrerEnOrden(NodoArbol nodo, StringBuilder fila) {
        if (nodo != null) {
            recorrerEnOrden(nodo.left, fila);
            fila.append(nodo.ticket).append(System.lineSeparator());
            recorrerEnOrden(nodo.right, fila);
        }
    }

    private int altura(NodoArbol nodo) {
        return nodo == null ? 0 : nodo.altura;
    }

    private void actualizarAltura(NodoArbol nodo) {
        nodo.altura = 1 + Math.max(altura(nodo.left), altura(nodo.right));
    }

    private int factorBalance(NodoArbol nodo) {
        return altura(nodo.left) - altura(nodo.right);
    }

    // Las rotaciones mantienen el árbol AVL incluso con números consecutivos.
    private NodoArbol balancear(NodoArbol nodo) {
        actualizarAltura(nodo);
        int balance = factorBalance(nodo);
        if (balance > 1) {
            if (factorBalance(nodo.left) < 0) {
                nodo.left = rotarIzquierda(nodo.left);
            }
            return rotarDerecha(nodo);
        }
        if (balance < -1) {
            if (factorBalance(nodo.right) > 0) {
                nodo.right = rotarDerecha(nodo.right);
            }
            return rotarIzquierda(nodo);
        }
        return nodo;
    }

    private NodoArbol rotarIzquierda(NodoArbol nodo) {
        NodoArbol nuevaRaiz = nodo.right;
        nodo.right = nuevaRaiz.left;
        nuevaRaiz.left = nodo;
        actualizarAltura(nodo);
        actualizarAltura(nuevaRaiz);
        return nuevaRaiz;
    }

    private NodoArbol rotarDerecha(NodoArbol nodo) {
        NodoArbol nuevaRaiz = nodo.left;
        nodo.left = nuevaRaiz.right;
        nuevaRaiz.right = nodo;
        actualizarAltura(nodo);
        actualizarAltura(nuevaRaiz);
        return nuevaRaiz;
    }
}
