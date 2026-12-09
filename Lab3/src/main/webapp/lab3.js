
const canvas = document.getElementById("graph")
const ctx = canvas.getContext("2d")

const centerX = canvas.width / 2
const centerY = canvas.height / 2

const umx = (canvas.width * 0.9) / 10
const umy = (canvas.height * 0.9) / 10

const form = document.getElementById("point-form")
const tableBody = document.getElementById("results-body")

let r = Number(document.querySelector('input[name="r"]:checked')?.value || 0)

const results = Array.from(tableBody.rows)
    .filter(row => row.cells.length === 6)
    .map(row => ({
        x: Number(row.cells[0].textContent),
        y: Number(row.cells[1].textContent)
    }))
    .filter(dot => Number.isFinite(dot.x) && Number.isFinite(dot.y))

document.querySelectorAll('input[name="r"]').forEach(input => {
    input.addEventListener("change", function() {
        r = Number(input.value)
        drawArea()
    })
})

form.addEventListener("submit", function(event) {
    if (!validateCoordinates()) {
        event.preventDefault()
    }
})

canvas.addEventListener("click", function(event) {
    if (r === 0) {
        alert("Сначала выберите радиус R!")
        return
    }

    const rect = canvas.getBoundingClientRect()

    const mouseX = (event.clientX - rect.left) * canvas.width / rect.width
    const mouseY = (event.clientY - rect.top) * canvas.height / rect.height

    const x = Number(((mouseX - centerX) / umx).toFixed(4))
    const y = Number(((centerY - mouseY) / umy).toFixed(4))

    const graphForm = document.createElement("form")
    graphForm.method = "POST"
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
            centerX - r * umx,
            centerY,
            r * umx,
            r / 2 * umy
        )

        ctx.beginPath()
        ctx.moveTo(centerX, centerY)
        ctx.lineTo(centerX - r * umx, centerY)
        ctx.lineTo(centerX, centerY - r / 2 * umy)
        ctx.closePath()
        ctx.fill()

        ctx.beginPath()
        ctx.moveTo(centerX, centerY)

        ctx.arc(
            centerX,
            centerY,
            r * umx,
            -Math.PI / 2,
            0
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

    ctx.fillText("R", centerX + r * umx + 5, centerY - 20)
    ctx.fillText("-R", centerX - r * umx - 25, centerY - 10)

    ctx.fillText("R", centerX + 30, centerY - r * umy - 5)
    ctx.fillText("R/2", centerX - 30, centerY - r / 2 * umy - 5)
    ctx.fillText("-R/2", centerX - 35, centerY + r / 2 * umy + 17)
}

function validateCoordinates() {
    const selectedX = document.querySelector('input[name="x"]:checked')
    const yValue = document.getElementById("y").value.trim()
    const selectedR = document.querySelector('input[name="r"]:checked')

    if (!selectedX) {
        alert("Выберите X!")
        return false
    }

    if (yValue === "" ||
        !Number.isFinite(Number(yValue)) ||
        Number(yValue) < -3 ||
        Number(yValue) > 3) {

        alert("Введите корректное число Y от -3 до 3!")
        return false
    }

    if (!selectedR) {
        alert("Выберите R!")
        return false
    }

    return true
}

drawArea()
