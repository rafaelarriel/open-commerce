# Catalog manufacturer integrity — pending

Status: deferred as a known business integrity limitation for Catalog Core.

The same limitation applies to ItemSupplier: subsequent Partner deactivation or removal of SUPPLIER can leave an existing relationship commercially invalid. New associations, reactivations and selection as preferred require an eligible Partner; historical associations remain.

An item must reference a partner with the MANUFACTURER role. A foreign key to partners alone does not enforce that role. Validating during item creation is insufficient because a later or concurrent Partner update can remove the role. Catalog cannot call Partner internals, and Partner must not depend on Catalog, so a cross-module application check alone would also need a concurrency-safe shared protocol.

New or changed manufacturer assignments are checked via PartnerApi for an active manufacturer. Existing references are retained if a partner is deactivated. Removing the MANUFACTURER role from a referenced partner is not prevented; concurrent changes can also invalidate an assignment. Evaluate a database constraint referencing the `(partner_id, kind)` key in `partner_kinds`, together with the effect of Hibernate collection updates and concurrent transactions, on both H2 and PostgreSQL. An alternative is a shared locking protocol with a narrowly scoped public contract.
