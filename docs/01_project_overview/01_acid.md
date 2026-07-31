# ACID

A - Atomicity: The "all or nothing" principle. If a transaction consists of multiple steps, either all steps are
completed successfully or none are. If a single step fails, the database rolls back the transaction to its initial
state.

C - Consistency: Ensures that the database transitions from one valid state to another. All rules, integrity
constraints, and validations defined in the database must be respected.

I - Isolation: Ensures that the concurrent execution of multiple transactions leaves the database in the same state as
if they had been executed sequentially. A transaction in progress should not be affected by another occurring
simultaneously.

D - Durability: Once a transaction is successfully committed, the changes persist permanently (even in the event of a
power outage or server crash).
