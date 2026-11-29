# КС-грамматика входного языка:

```
G = (VN, VT, P, S),   VN = {S, E, T, F},   VT = {num, +, -, *, /, (, )}

P:
1. S → E
2. E → E + T
3. E → E - T
4. E → T
5. T → T * F
6. T → T / F
7. T → F
8. F → ( E )
9. F → num
```

# Схема синтаксически управляемого перевода:

```
T = (VN, VT₁, VT₂, R, S),   VN = {S, E, T, F},
VT₁ = {num, +, -, *, /, (, )},   VT₂ = {num, +, -, *, /}

R:
S → E,           E
E → E + T,       E T +
E → E - T,       E T -
E → T,           T
T → T * F,       T F *
T → T / F,       T F /
T → F,           F
F → ( E ),       E
F → num,         num
```

# МП-преобразователь

[Определение](transducer.json)

```
P = (Q, V, Z, V`, δ, q0, Z, F)
Q = {q0, q1, q2, q3, q4, q5, q6, q7, q8}
V = {num, +, -, *, /, (, ), ⊥} V` = {num, +, -, *, /}
Z = {Z, (, +, -, *, /}
F = {q8}
```