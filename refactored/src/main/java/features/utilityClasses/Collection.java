package features.utilityClasses;

import java.util.ArrayList;
import java.util.Optional;
import java.util.function.Predicate;

public class Collection<T> {
    private ArrayList<T> items = new ArrayList<>();

    public ArrayList<T> getCollection() {
        return items;
    }

    public void addCollectable(T item) {
        items.add(item);
    }

    public void removeCollectable(T item) {
        items.remove(item);
    }

    public Optional<T> findFirst(Predicate<? super T> matches) {
        return items.stream().filter(matches).findFirst();
    }
}
