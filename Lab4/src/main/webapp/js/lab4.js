const canvas = document.getElementById("graph")
const ctx = canvas.getContext("2d")

const centerX = canvas.width / 2
const centerY = canvas.height / 2

const umx = (canvas.width * 0.9) / 10
const umy = (canvas.height * 0.9) / 10

const form = document.getElementById("point-form")
const tableBody = document.getElementById("results-body")

const xInput = document.getElementById("x")
const rInput = document.getElementById("r")

const allowedX = [
    -2, -1.5, -1, -0.5, 0,
    0.5, 1, 1.5, 2
]

const allowedR = [1, 1.5, 2, 2.5, 3]

const savedR = Number(
    new URLSearchParams(window.location.search).get("r")
)

let r = allowedR.includes(savedR) ? savedR : 0

const results = Array.from(tableBody.rows)
    .filter(row => row.cells.length === 6)
    .map(row => ({
        x: Number(row.cells[0].textContent),
        y: Number(row.cells[1].textContent)
    }))
    .filter(dot => Number.isFinite(dot.x) && Number.isFinite(dot.y))

document.querySelectorAll("button[data-x]").forEach(button => {
    button.addEventListener("click", function() {
        xInput.value = button.dataset.x

        document.querySelectorAll("button[data-x]").forEach(btn => {
            btn.classList.remove("selected")
        })

        button.classList.add("selected")
    })
})

document.querySelectorAll("button[data-r]").forEach(button => {
    button.addEventListener("click", function() {
        r = Number(button.dataset.r)
        rInput.value = r

        document.querySelectorAll("button[data-r]").forEach(btn => {
            btn.classList.remove("selected")
        })

        button.classList.add("selected")

        drawArea()
    })

    if (Number(button.dataset.r) === r) {
        rInput.value = r
        button.classList.add("selected")
    }
})

form.addEventListener("submit", function(event) {
    if (!validateCoordinates()) {
        event.preventDefault()
    }
})

canvas.addEventListener("click", function(event) {
    if (!allowedR.includes(r)) {
        alert("Сначала выберите радиус R!")
        return
    }

    const rect = canvas.getBoundingClientRect()

    const mouseX =
        (event.clientX - rect.left) * canvas.width / rect.width

    const mouseY =
        (event.clientY - rect.top) * canvas.height / rect.height

    const x = Number(((mouseX - centerX) / umx).toFixed(4))
    const y = Number(((centerY - mouseY) / umy).toFixed(4))

    const graphForm = document.createElement("form")

    graphForm.method = "GET"
    graphForm.action = form.action

    for (const [name, value] of Object.entries({x, y, r})) {
        const input = document.createElement("input")

        input.type = "hidden"
        input.name = name
        input.value = value

        graphForm.appendChild(input)
    }

    document.body.appendChild(graphForm)
    graphForm.submit()
})

function drawAllDots() {
    for (const dot of results) {
        drawDot(dot.x, dot.y)
    }
}

function drawDot(x, y) {
    ctx.beginPath()
    ctx.fillStyle = "rgb(255, 0, 0)"

    ctx.arc(
        centerX + x * umx,
        centerY - y * umy,
        4,
        0,
        Math.PI * 2
    )

    ctx.fill()
    ctx.closePath()
    ctx.fillStyle = "black"
}

function drawCoordinatePlane() {
    ctx.fillStyle = "black"
    ctx.strokeStyle = "black"
    ctx.lineWidth = 1

    ctx.beginPath()

    ctx.moveTo(0, centerY)
    ctx.lineTo(canvas.width, centerY)

    ctx.moveTo(centerX, canvas.height)
    ctx.lineTo(centerX, 0)

    ctx.moveTo(canvas.width, centerY)
    ctx.lineTo(canvas.width - 20, centerY - 10)

    ctx.moveTo(canvas.width, centerY)
    ctx.lineTo(canvas.width - 20, centerY + 10)

    ctx.moveTo(centerX, 0)
    ctx.lineTo(centerX - 10, 20)

    ctx.moveTo(centerX, 0)
    ctx.lineTo(centerX + 10, 20)

    ctx.stroke()
    ctx.closePath()

    ctx.font = "16px Arial"

    ctx.fillText("x", canvas.width - 10, centerY + 25)
    ctx.fillText("y", centerX + 20, 20)
    ctx.fillText("0", centerX - 15, centerY + 20)

    for (let i = -5; i <= 5; i++) {
        if (i === 0) {
            continue
        }

        ctx.beginPath()
        ctx.moveTo(centerX + i * umx, centerY + 5)
        ctx.lineTo(centerX + i * umx, centerY - 5)
        ctx.stroke()

        ctx.fillText(
            i,
            centerX - 5 + i * umx,
            centerY + 25
        )

        ctx.beginPath()
        ctx.moveTo(centerX + 5, centerY - i * umy)
        ctx.lineTo(centerX - 5, centerY - i * umy)
        ctx.stroke()

        ctx.fillText(
            i,
            centerX + 10,
            centerY + 5 - i * umy
        )
    }
}

function drawArea() {
    ctx.clearRect(0, 0, canvas.width, canvas.height)

    ctx.fillStyle = "rgba(115, 115, 213, 0.5)"

    if (r > 0) {
        ctx.fillRect(
            centerX,
            centerY,
            r * umx,
            r * umy
        )

        ctx.beginPath()
        ctx.moveTo(centerX, centerY)
        ctx.lineTo(centerX + r / 2 * umx, centerY)
        ctx.lineTo(centerX, centerY - r / 2 * umy)
        ctx.closePath()
        ctx.fill()

        ctx.beginPath()
        ctx.moveTo(centerX, centerY)

        ctx.ellipse(
            centerX,
            centerY,
            r / 2 * umx,
            r / 2 * umy,
            0,
            Math.PI / 2,
            Math.PI
        )

        ctx.closePath()
        ctx.fill()
    }

    drawCoordinatePlane()
    drawR()
    drawAllDots()
}

function drawR() {
    if (r === 0) {
        return
    }

    ctx.fillStyle = "black"
    ctx.font = "16px Arial"

    ctx.fillText(
        "R",
        centerX + r * umx + 5,
        centerY - 20
    )

    ctx.fillText(
        "R/2",
        centerX + r / 2 * umx,
        centerY - 20
    )

    ctx.fillText(
        "-R/2",
        centerX - r / 2 * umx - 20,
        centerY - 20
    )

    ctx.fillText(
        "R/2",
        centerX + 30,
        centerY - r / 2 * umy
    )

    ctx.fillText(
        "-R/2",
        centerX + 30,
        centerY + r / 2 * umy
    )

    ctx.fillText(
        "-R",
        centerX + 30,
        centerY + r * umy
    )
}

function validateCoordinates() {
    const xValue = xInput.value
    const yValue = document.getElementById("y").value.trim()

    if (xValue === "" || !allowedX.includes(Number(xValue))) {
        alert("Выберите X!")
        return false
    }

    if (yValue === "" ||
        !Number.isFinite(Number(yValue)) ||
        Number(yValue) <= -3 ||
        Number(yValue) >= 5) {

        alert("Введите корректное число Y от -3 до 5!")
        return false
    }

    if (!allowedR.includes(r)) {
        alert("Выберите R!")
        return false
    }

    return true
}

document.querySelectorAll("time[data-timestamp]").forEach(element => {
    const timestamp = Number(element.dataset.timestamp)
    const date = new Date(timestamp * 1000)

    element.textContent =
        date.toLocaleDateString("ru-RU") + " " +
        date.toLocaleTimeString("ru-RU")
})

drawArea()