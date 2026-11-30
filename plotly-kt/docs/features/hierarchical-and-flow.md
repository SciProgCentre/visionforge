# Hierarchical & Flow Diagrams in Plotly.kt

`plotly-kt` provides builders for multi-level hierarchical trees, nested partitions, network flow transfers, and conversion funnels.

---

## 1. Treemap (`treemap`)

Displays hierarchical tree structures through nested rectangular partitions with drilldown support.

```kotlin
plot {
    treemap {
        labels("World", "Europe", "Asia", "France", "Germany", "Japan", "China")
        parents("", "World", "World", "Europe", "Europe", "Asia", "Asia")
        values(100, 40, 60, 18, 22, 25, 35)
        branchvalues = BranchValues.total
        textinfo = TextInfo.label_plus_value
        pathbar {
            visible = true
        }
    }
}
```

---

## 2. Sunburst (`sunburst`)

Radial multi-tier ring diagram for tree-structured hierarchies.

```kotlin
plot {
    sunburst {
        labels("Total", "North", "South", "East", "West")
        parents("", "Total", "Total", "Total", "Total")
        values(1000, 300, 250, 250, 200)
        insidetextorientation = InsideTextOrientation.radial
    }
}
```

---

## 3. Icicle (`icicle`)

Partition chart showing hierarchical branching along horizontal or vertical stacks.

```kotlin
plot {
    icicle {
        labels("All", "Engineering", "Marketing", "Backend", "Frontend")
        parents("", "All", "All", "Engineering", "Engineering")
        values(50, 30, 20, 18, 12)
        tiling {
            orientation = Orientation.h
        }
    }
}
```

---

## 4. Sankey Flow Diagrams (`sankey`)

Visualizes quantitative flow networks (e.g. energy transfers, financial budgets, supply chains).

```kotlin
plot {
    sankey {
        node {
            label("Source A", "Source B", "Target X", "Target Y")
            color("royalblue")
            pad = 15
            thickness = 20
        }
        link {
            source(0, 0, 1, 1)
            target(2, 3, 2, 3)
            value(8, 4, 2, 8)
        }
    }
}
```

---

## 5. Funnel & FunnelArea (`funnel`, `funnelArea`)

Operational stages and conversion pipeline metrics.

```kotlin
plot {
    funnel {
        y("Impressions", "Clicks", "Signups", "Purchases")
        x(50000, 12000, 3500, 950)
        textinfo = "value+percent initial"
    }
}
```
