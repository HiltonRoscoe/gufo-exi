# gUFO-EXI

A gUFO specification ontology of Efficient XML Interchange (EXI) Format 1.0 (Second Edition), W3C Recommendation 11 February 2014, the EXI Profile of 9 September 2014, and Canonical EXI of 7 June 2018. Namespace `https://hiltonroscoe.com/ns/gufo/exi#`. Turtle prefix `exi`.

The gate is `com.hiltonroscoe.gufo:gufo-harness`. This repository does not vendor gUFO or the gUFO shapes. `Bundled.gufoOntology()` and `Bundled.gufoShapes()` supply them. Manifest and registry terms are `https://hiltonroscoe.com/ns/gufo/coverage#`, prefix `cov`, from `com.hiltonroscoe.gufo:gufo-coverage`. The spine declares `cov:clauseNumber` and does not import the vocabulary.

## Edition

The pinned copies are `references/REC-exi-20140211.html`, `references/REC-exi-profile-20140909.html`, and `references/REC-exi-c14n-20180607.html`. Best Practices (Working Draft 19 December 2007) and Impacts (Working Draft 3 September 2008) are in the member list. They are recorded and are not axiomatized. The format Candidate Recommendation of 8 December 2009 and the profile Working Draft of 31 July 2012 are earlier drafts. They are recorded and are not second languages.

## Stream decision

An EXI stream is an abstract sequence of events that encodes an information set. It aligns with that information set. It is not a subclass of an XML document, of an information set, or of a document information item. There is no class named Document.

## Reference decisions

The bibliographic entry for the infoset names XML Information Set (Second Edition), 4 February 2004. That is the modeled edition, so the spine imports `https://hiltonroscoe.com/ns/gufo/infoset#` and `https://hiltonroscoe.com/ns/gufo/infoset#information-items` at `79df01ee3c2f90f9bda295dac64bb0a4145d7ff6`. Information items are not redeclared.

Schema-informed grammars use the XSD structures ontology. The spine imports `https://hiltonroscoe.com/ns/gufo/xsdstr#` and `https://hiltonroscoe.com/ns/gufo/xsdstr#components` at `8382c64c0db3ab3e34429a59ae107d6497d73014`. An element declaration there is a powertype over element information items. It is not an element. A schema-informed element grammar uses that declaration and is not a subclass of it. The bibliographic entry names XML Schema Part 1: Structures Second Edition, 28 October 2004. The structures ontology models XSD 1.1 Part 1, 5 April 2012. Those strings differ, so the citation record does not use `cit:modeledBy`. The components document imports the validation module, which declares `ValidationRun` once. This ontology does not declare that class.

The value classes live in the datatypes ontology the structures ontology already imports. The spine imports `https://hiltonroscoe.com/ns/gufo/xsddt#` and `https://hiltonroscoe.com/ns/gufo/xsddt#values` at `2d5a1163de507439da746c42cb012625c5a865ce`. An atomic value is `xsddt:AtomicValue`. A datatype is `xsddt:Datatype`. A simple type definition is `xsddt:SimpleTypeDefinition`. Those classes are not redeclared. The 2004 datatypes citation does not use `cit:modeledBy`.

XML 1.0 (Fifth Edition), XML 1.1 (Second Edition), and both Namespaces editions are citations. They are not imports. This repository does not import XQuery.

A profile stream is a conforming EXI stream with grammar capping and local-value capping. A canonical EXI stream is a conforming EXI stream. Canonical EXI uses pre-compression where the format would have used compression, so a canonical stream is disjoint with a compressed stream. Neither recommendation is a second language. The three recommendations define one EXI language.

An encoding run is an event. A canonicalization run is an event. An EXI processor is an object, a kind of functional complex. The processor is not the run.

## Event-B

`eventb/` reads the pinned editions as Camille text and a coverage registry. The OWL modules stay as they are.

Five developments each keep one phase and one gluing flag. `grammar-cap` limits grammar learning for a schema-informed stream (profile section 3). `learning-disable` inserts the `xsi:type` stand-in when learning is disabled for one element and a new built-in element grammar (profile section 3.1). `local-value` cites a local-value reference while the profile parameter keeps local partitions (profile section 4). `precompression` computes the canonical form as pre-compression when compression is set (Canonical EXI section 4.1). `datatype-map` reports an error when a decoder that does not implement the datatype representation map meets that option in the header (EXI section 10.2).

`eventb/obligations-coverage.ttl` records the other clauses. The string-table miss, built-in grammar creation, learned productions, later elements of one QName, block and channel grouping, the learning bound, the second mechanism's event-code length, padding bits, and the right-hand-side step stay recorded with the formula the checker rejects. `./mvnw test` checks the coverage rows against the generated Rodin text. `.github/workflows/eventb.yml` runs `autoprove --strict`.

## Gate

```powershell
.\ci\gate.ps1
```

On a Unix checkout, `./mvnw test`. Sibling checkouts `../gufo-markup`, `../gufo-citation`, `../gufo-infoset`, `../gufo-xsd11-structures`, and `../gufo-xsd11-datatypes` supply the imports. `GUFO_SIBLINGS` may point at a directory that holds those checkouts when they are not siblings of this repository.

The gate is the OWL 2 DL profile, HermiT consistency and coherence, gUFO SHACL, the gUFO use-rules audit, the competency catalog, clause coverage, and the reference audit. `cq/foundational-cq.ttl` and `cq/exi-cq.ttl` are the question lists. A negative is an inconsistency probe or an asserted `owl:disjointWith`.

The gUFO categorization shape reports the sample element declaration, because a specific declaration is an instance of the structures powertype and is not a subclass of the element information item. That is the one accepted shape report.

Definitions in the Turtle are original wording. `exi:specQuote` is declared and unused.

## Layout

```
references/REC-exi-20140211.html
references/REC-exi-profile-20140909.html
references/REC-exi-c14n-20180607.html
ontology/foundational.ttl       spine. Imports gUFO, markup, the infoset, structures, and datatypes. No domain class
ontology/format.ttl             stream, header, events, options, processor, and encoding run
ontology/grammars.ttl           built-in and schema-informed grammars, string table, block, and channel
ontology/profile.ttl            EXI Profile of 9 September 2014
ontology/canonical.ttl          Canonical EXI of 7 June 2018
ontology/alignment.ttl          markup:alignsWith the information set and its items
ontology/references.ttl         citation records
ontology/examples.ttl           one language, one declaration, one stream, two runs
ontology/clauses.ttl            leaf manifest
ontology/coverage.ttl           one Coverage- entry per leaf
cq/                             competency-question catalogs
docs/clause-map.md
eventb/                         Camille developments and the coverage registry
```
