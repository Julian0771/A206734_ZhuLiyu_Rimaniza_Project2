# SiramIQ — from a record to a shared water ledger

*SDG 6 · Clean Water and Sanitation  |  ZHU LIYU · A206734*

TTTM2213  ·  PROJECT 2  ·  PROBLEM STATEMENT

## Where Project 1 stopped

Project 1 built an app that could tell a smallholder how much water left the pump in a week. It could not do the three things that decide whether such an app survives contact with a real farm. The record died with the process, because the brief ruled out any database. The app could not see the sky, so it could not tell a farmer that tomorrow's rain makes tonight's watering unnecessary. And every farm was an island: a leak found at one plot was invisible to the neighbour upstream who was about to water the same canal.

Project 2 is the same SDG 6 story continued, not a new one. The question it answers is what changes when the record stops being a session and becomes a ledger: one that survives the phone being switched off, one that knows what the weather is about to do, and one the whole village can read.

## The problem, restated

A smallholder decides when to irrigate from habit and from how the soil looks. Nothing in that decision is measured, so over-watering and correct watering look identical, and a burst hose looks the same as evaporation. SDG 6 target 6.4 asks for a rise in water-use efficiency; agriculture is the largest freshwater user on earth, which means a few per cent at plot level is not a rounding error at catchment level. The gap is not motivation. The gap is that the three facts that would change the decision — what I used last week, what the sky will do tomorrow, and what my neighbour already knows — are all outside the farmer's head and outside any single phone.

## What the app does now

SiramIQ keeps the Project 1 habit of one form, three fields, one tap, and adds three sources of truth around it. Every watering is written to a Room database, so Home, History, Insights and the weekly goal all survive a restart and still agree with each other, because they are all reading the same table rather than the same list in memory. The Log watering screen can stamp an entry with the phone's GPS position, which turns "somewhere on the farm" into a pair of coordinates that later screens can use. A new Rain advisor screen sends those coordinates to Open-Meteo, receives four days of rainfall, and turns the numbers into one sentence about whether this cycle can be skipped, halved, or run as planned. A new Community wall screen publishes what a farmer saved, or where a hose burst, to Firestore, so every phone in the village sees it within a second and the report carries the coordinates of the leak.

The four technical pillars are therefore not four demos bolted onto a working app. They are the three missing facts, each served by the mechanism that fits it: Room for what only this phone knows, an HTTP API for what the sky knows, Firestore for what the village knows, and the GPS sensor for the one piece of context that connects all three — where the water was used.

## Why this shape, and what it costs

The design rule from Project 1 still holds: the measurement has to be cheaper than the habit it replaces. That is why the sensor is never a separate chore. Tapping "Tag" on the form is one extra tap, and it is optional; a farmer who refuses location permission still gets a working ledger, and only the two features that genuinely need a position degrade. The same rule shapes the cloud: posting to the wall is a two-field form, not an account system, because asking a farmer to register would cost more than the leak is worth.

The honest cost is that the app now has four failure modes instead of none. A network request can time out, a location fix can never arrive, Firestore can be unreachable, and a database can be opened on a device that has an older version of it. Each of those is handled as a state rather than an exception: the weather screen keeps its last forecast and shows the error beside it, the form saves without a location, the community screen explains what is missing instead of crashing, and the database is kept in a separate file from the Lab 5 one so that upgrading never has to guess at a migration. The app is more useful and less certain at the same time, and saying so is part of the design.

## Scope

Nine screens share one ViewModel: Sign in, Home, History, Entry details, Log watering, Weekly insights, Weekly goal, Rain advisor and Community wall. Room is the single source of truth for personal data; Firestore holds only the shared collection and never the private ledger; Open-Meteo is read-only and needs no key, so the repository runs for anyone who clones it. The Project 2 VSR is a sub-component of the e-Portfolio, uploaded to YouTube as Unlisted and linked from the portfolio page together with Lab 1 to Lab 5 and Project 1.
