# SiramIQ — Making irrigation water visible

*SDG 6 · Clean Water and Sanitation  |  ZHU LIYU · A206734*

TTTM2213  ·  PROJECT 1  ·  PROBLEM STATEMENT

## The problem

A smallholder with three or four plots decides when to irrigate by looking at the soil and by habit, not by measuring. Water is pumped from a canal or a borehole and applied until the plot looks wet enough. Nobody writes down how much went where, so after a dry week nobody can answer a basic question: how much water did the chilli plot actually receive? Without that record, over-watering is indistinguishable from correct watering, and a leak in a hose is indistinguishable from evaporation.

## Why it matters

SDG 6 is about clean water and sanitation, and its target 6.4 is specifically to increase water-use efficiency. Agriculture is the largest user of freshwater worldwide, so a few per cent saved at plot level is not a rounding error at catchment level. The same waste has a second cost: water that runs off the plot carries fertiliser into drains, which is the water-quality half of the same goal. The practical difficulty is not that farmers refuse to save water; it is that nothing in their day tells them how much they used. What is not measured cannot be managed.

## The app

SiramIQ turns every watering into a record and every record into feedback. It has six screens. Home shows the running weekly total against a goal and the most recent entries. History lists every entry, newest first, and each row opens an Entry details screen that was reached through a route argument carrying only the entry id. Log watering is the input screen: pick a plot, type millilitres, add a note. Weekly insights groups the same entries by plot and draws a bar per plot, so the heaviest consumer is obvious at a glance, and the closing sentence of that screen is generated from the data rather than written by hand. Weekly goal lets the farmer move the target, and Home reflects the new percentage immediately.

## Why this shape solves the problem

The design follows one rule: the measurement has to be cheaper than the habit it replaces. One form, three fields, one tap to save. Everything that produces insight is derived from that same list rather than typed in a second time, so the summary cannot drift away from the records. Because the goal is editable, the app supports a feedback loop instead of a report: the farmer sets a target they believe in, watches the bar on the home screen, and changes one behaviour next week. That loop, not the screen count, is what makes the app a tool rather than a form.

## Scope

All state lives in a single ViewModel and is shared by the six screens through Navigation Compose. There is deliberately no Room database and no cloud service: the project brief rules them out, so an entry lives as long as the process that created it. Persistence is the obvious next step and a separate topic, not something the interface pretends to have.
