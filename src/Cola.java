public class Cola<T> {
    private Node<T> first;
    private Node<T> last;

    public void encolar(T dato) {
        Node<T> nuevo = new Node<>(dato);
        if (estaVacia()) {
            first = nuevo;
        } else {
            last.setNext(nuevo);
        }
        last = nuevo;
    }

    public T desencolar() {
        if (estaVacia()) {
            return null;
        }
        T dato = first.getDato();
        first = first.getNext();
        if (first == null) {
            last = null;
        }
        return dato;
    }

    public boolean estaVacia() {
        return first == null;
    }

    void copiarEn(Cola<T> destino) {
        Node<T> actual = first;
        while (actual != null) {
            destino.encolar(actual.getDato());
            actual = actual.getNext();
        }
    }

    public void eliminar(T dato) {
        Node<T> anterior = null;
        Node<T> actual = first;
        while (actual != null && !actual.getDato().equals(dato)) {
            anterior = actual;
            actual = actual.getNext();
        }
        if (actual == null) {
            return;
        }
        if (anterior == null) {
            desencolar();
        } else {
            anterior.setNext(actual.getNext());
            if (actual == last) {
                last = anterior;
            }
        }
    }
}
