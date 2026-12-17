import kotlinx.browser.document
import kotlinx.browser.window
import org.w3c.dom.HTMLElement

private val symbols = listOf("🍎", "🍇", "🍉", "🍒", "🍑", "🍋", "🥝", "🍐")

private class Card(val value: Int, val el: HTMLElement) {
    var open = false
}

private var opened = mutableListOf<Card>()
private var moves = 0
private var found = 0
private var locked = false
private var startTime = 0.0
private var timerId = -1

fun main() {
    document.getElementById("restart")!!.addEventListener("click", { newGame() })
    document.getElementById("again")!!.addEventListener("click", { newGame() })
    val best = loadBest()
    if (best > 0) setText("best", best.toString())
    newGame()
}

private fun setText(id: String, text: String) {
    document.getElementById(id)?.textContent = text
}

private fun loadBest(): Int =
    try { window.localStorage.getItem("juft-kt-best")?.toIntOrNull() ?: 0 } catch (e: Throwable) { 0 }

private fun saveBest(value: Int) {
    try { window.localStorage.setItem("juft-kt-best", value.toString()) } catch (e: Throwable) { }
}

private fun newGame() {
    if (timerId != -1) window.clearInterval(timerId)
    timerId = -1
    startTime = 0.0
    moves = 0
    found = 0
    locked = false
    opened.clear()
    setText("moves", "0")
    setText("time", "0:00")
    document.getElementById("overlay")!!.classList.add("hide")

    val grid = document.getElementById("grid")!!
    grid.innerHTML = ""
    val deck = (symbols.indices + symbols.indices).shuffled()
    for (v in deck) {
        val el = document.createElement("button") as HTMLElement
        el.className = "card"
        val card = Card(v, el)
        el.addEventListener("click", { flip(card) })
        grid.appendChild(el)
    }
}

private fun show(c: Card, on: Boolean) {
    c.open = on
    c.el.textContent = if (on) symbols[c.value] else ""
    if (on) c.el.classList.add("on") else c.el.classList.remove("on")
}

private fun flip(c: Card) {
    if (locked || c.open) return
    if (startTime == 0.0) {
        startTime = window.performance.now()
        timerId = window.setInterval({ setText("time", fmt(elapsed())) }, 500)
    }
    show(c, true)
    opened.add(c)
    if (opened.size < 2) return

    moves++
    setText("moves", moves.toString())
    val a = opened[0]
    val b = opened[1]
    if (a.value == b.value) {
        a.el.classList.add("ok")
        b.el.classList.add("ok")
        opened.clear()
        found++
        if (found == symbols.size) win()
    } else {
        locked = true
        window.setTimeout({
            show(a, false)
            show(b, false)
            opened.clear()
            locked = false
        }, 800)
    }
}

private fun elapsed(): Int = ((window.performance.now() - startTime) / 1000).toInt()

private fun fmt(s: Int): String = "${s / 60}:${(s % 60).toString().padStart(2, '0')}"

private fun win() {
    window.clearInterval(timerId)
    timerId = -1
    val best = loadBest()
    val record = best == 0 || moves < best
    if (record) {
        saveBest(moves)
        setText("best", moves.toString())
    }
    val extra = if (record) " Yangi rekord!" else ""
    setText("result", "$moves yurishda, ${fmt(elapsed())} vaqtda topdingiz.$extra")
    window.setTimeout({ document.getElementById("overlay")!!.classList.remove("hide") }, 500)
}
