# Financial & KPI Metrics in Plotly.kt

`plotly-kt` provides builders for financial charts, cumulative waterfall variance, and executive KPI indicators with gauge / bullet meters.

---

## 1. Indicator & Gauge Meters (`indicator`)

Displays numeric metrics, deltas relative to target references, and radial/bullet gauges.

```kotlin
plot {
    indicator {
        mode = IndicatorMode.`number+delta+gauge`
        value = 385
        title {
            text = "Server Throughput (req/s)"
        }
        delta {
            reference = 350
            relative = false
        }
        gauge {
            shape = "angular"
            axis {
                range = listOf(0, 500)
            }
            step {
                range(0, 250)
                color("lightgray")
            }
            step {
                range(250, 400)
                color("gray")
            }
            threshold {
                value = 450
            }
        }
    }
}
```

---

## 2. Waterfall Charts (`waterfall`)

Shows positive additions, negative deductions, and intermediate subtotals.

```kotlin
plot {
    waterfall {
        x("Sales", "Consulting", "Net Revenue", "Purchases", "Tax", "Profit")
        y(60, 80, 0, -40, -20, 0)
        measure("relative", "relative", "total", "relative", "relative", "total")
        text("+60", "+80", "140", "-40", "-20", "80")
    }
}
```

---

## 3. Candlestick (`candlestick`)

Financial open-high-low-close (OHLC) asset price trading charts.

```kotlin
plot {
    candlestick {
        x("2026-01-01", "2026-01-02", "2026-01-03")
        open(100.0, 105.0, 102.0)
        high(110.0, 108.0, 115.0)
        low(95.0, 100.0, 101.0)
        close(105.0, 102.0, 114.0)
    }
}
```
