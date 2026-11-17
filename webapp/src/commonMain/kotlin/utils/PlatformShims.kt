package utils

/**
 * Drobné náhrady JVM typů, na kterých visí MongeState.
 *
 * Wasm běží v jednom vlákně, takže atomicita ani concurrent kolekce nejsou
 * potřeba – jde čistě o to udržet stejný tvar API, aby portovaný kód
 * z desktopu nemusel měnit volání.
 */
class AtomicBoolean(initial: Boolean = false) {
    var value: Boolean = initial

    fun get(): Boolean = value

    fun set(newValue: Boolean) {
        value = newValue
    }

    fun compareAndSet(expected: Boolean, newValue: Boolean): Boolean {
        if (value != expected) return false
        value = newValue
        return true
    }

    fun getAndSet(newValue: Boolean): Boolean {
        val previous = value
        value = newValue
        return previous
    }
}

/** Náhrada za `imgui.type.ImInt` – držák celého čísla s tvarem get()/set(). */
class ImInt(private var data: Int = 0) {
    fun get(): Int = data

    fun set(newValue: Int) {
        data = newValue
    }
}

/**
 * Náhrada za `java.lang.System`. Na JVM se `System.currentTimeMillis()` volá
 * bez importu (java.lang je implicitní), na wasm ne – porty proto přidávají
 * `import utils.System` a volání zůstávají beze změny.
 */
expect object System {
    fun currentTimeMillis(): Long
}

/**
 * Náhrada za `kotlin.synchronized`. Wasm běží v jednom vlákně, takže zámek
 * nemá co hlídat – blok se jen spustí. Musí zůstat `inline`, protože portovaný
 * kód uvnitř bloku používá nelokální `return`.
 */
inline fun <R> synchronized(lock: Any, block: () -> R): R = block()

/**
 * Náhrada za `java.util.WeakHashMap`. Slabé reference wasm nenabízí, takže jde
 * o obyčejnou mapu – klíč (MongeState) drží naživu i po zavření záložky.
 * Instancí MongeState je řádově tolik, kolik má uživatel záložek, takže je to
 * přijatelné; kdyby vadilo, musí volající cache při zavření záložky vyprázdnit.
 */
class WeakHashMap<K, V> : MutableMap<K, V> by mutableMapOf()

/**
 * Náhrada za `java.util.IdentityHashMap`: klíče se porovnávají identitou (`===`), ne
 * přes `equals`. Wasm nemá `System.identityHashCode`, takže se klíče rozdělí do košů
 * podle běžného `hashCode()` a uvnitř koše se hledá identitou. Klíč proto nesmí během
 * pobytu v mapě měnit svůj `hashCode()` (u neměnných data class splněno).
 */
class IdentityHashMap<K : Any, V> {
    private val buckets = HashMap<Int, MutableList<Pair<K, V>>>()

    operator fun get(key: K): V? =
        buckets[key.hashCode()]?.firstOrNull { it.first === key }?.second

    operator fun set(key: K, value: V) {
        val bucket = buckets.getOrPut(key.hashCode()) { mutableListOf() }
        val index = bucket.indexOfFirst { it.first === key }
        if (index >= 0) bucket[index] = key to value else bucket += key to value
    }

    fun clear() = buckets.clear()
}
