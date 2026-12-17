# Partner-owned contacts and nested enums

Status: accepted for this milestone.

Entity-specific enums are nested and persisted by name. Contact is a separate module with an internal repository and service, exposed through ContactApi. Partner holds a nullable unique foreign key to Contact and calls the API within the same transaction. PUT replaces the complete representation: an omitted, null or empty contact removes the association and its owned record. Deactivation preserves it. No shared-contact or User behavior is implemented. The initial migration creates the schema because no earlier Partner migration exists in this repository. Future migrations must preserve Flyway history and migrate existing data.
