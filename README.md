Лабораторная №4 Лыба Данил P3210 Вариант 34543

доп №23:
23. ForwardedHeaderFilter и доверие к прокси
1. Формулировка. В Boot включён server.forward-headers-strategy=framework, приложение доступно напрямую и через прокси. Шаг 1: отправить X-Forwarded-For: 10.0.0.MARK`/`Forwarded: host=evil напрямую и обойти rate limit/подменить хост. Шаг 2: на основании этого ограничить доверенные прокси/PROXY protocol и проверять источник; проверить, что прямой клиент не подделывает.

2. Статья. S. Pletinckx, C. Kruegel, G. Vigna. A Large-Scale Measurement Study of the PROXY Protocol and its Security Implications. NDSS 2025. DOI: 10.14722/ndss.2025.242247.

3. Сводка. Таблица по trust boundaries и подмене. Строка отличия: статья про PROXY, на стенде ForwardedHeaderFilter. Следствие: проверять, кто именно trusted proxy.

4. Защита.

1.
Что изменится при прямом доступе? Проверить.
2.
Что будет при цепочке XFF? Проверить.
3.
Что изменится при PROXY protocol? Проверить.
