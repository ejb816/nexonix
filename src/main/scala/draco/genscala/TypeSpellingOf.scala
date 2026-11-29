package draco.genscala

import draco.format.dracon.Dracon

import draco._
import draco.scalatarget._

trait TypeSpellingOf extends Spelling

object TypeSpellingOf extends App with DracoType {
  override lazy val typeDefinition: TypeDefinition = TypeLoader.loadType(TypeName ("TypeSpellingOf", _namePackage = Seq ("draco", "genscala")))
  lazy val dracoType: Type[TypeSpellingOf] = Type[TypeSpellingOf] (typeDefinition)
  lazy val domainType: Domain[GenScala] = Domain[GenScala] (typeDefinition)

  def apply (
    _form: => Dracon
  ) : TypeSpellingOf = new TypeSpellingOf {
    lazy val form: Dracon = _form
    lazy val items: String => Seq[Dracon] = key => form.field(key).itemsOrEmpty.fold(Seq.empty, members => members)
    lazy val text: Dracon => String = member => TypeSpellingOf(member).value
    lazy val list: String => String = key => items(key).map(text).mkString(", ")
    lazy val named: String => String = name => (if (name == "draco.drake.Text") draco.drake.Present[Unit](()) else draco.drake.Absent[Unit]()).ifThenElse("String", name)
    lazy val source: String = (if (items("->").head.has("->")) draco.drake.Present[Unit](()) else draco.drake.Absent[Unit]()).ifThenElse("(" ++ text(items("->").head) ++ ")", text(items("->").head))
    lazy val product: String = (if (items("(,)").isEmpty) draco.drake.Present[Unit](()) else draco.drake.Absent[Unit]()).ifThenElse("Unit", "(" ++ list("(,)") ++ ")")
    lazy val keyed: String => String = key => (if (items(key).size == 1) draco.drake.Present[Unit](()) else draco.drake.Absent[Unit]()).ifThenElse("Set[" ++ list(key) ++ "]", "Map[" ++ list(key) ++ "]")
    lazy val bound: String => String = op => text(items(op).head) ++ " " ++ op ++ " " ++ text(items(op).last)
    lazy val applied: String = items("()").head.textOrEmpty.fold("", head => head) ++ "[" ++ items("()").tail.map(text).mkString(", ") ++ "]"
    override lazy val value: String = (if (form.has("->")) draco.drake.Present[Unit](()) else draco.drake.Absent[Unit]()).ifThenElse(source ++ " => " ++ text(items("->").last), (if (form.has("(,)")) draco.drake.Present[Unit](()) else draco.drake.Absent[Unit]()).ifThenElse(product, (if (form.has("[]")) draco.drake.Present[Unit](()) else draco.drake.Absent[Unit]()).ifThenElse("Seq[" ++ list("[]") ++ "]", (if (form.has("{}")) draco.drake.Present[Unit](()) else draco.drake.Absent[Unit]()).ifThenElse(keyed("{}"), (if (form.has("[]+")) draco.drake.Present[Unit](()) else draco.drake.Absent[Unit]()).ifThenElse("mutable.Buffer[" ++ list("[]+") ++ "]", (if (form.has("{}+")) draco.drake.Present[Unit](()) else draco.drake.Absent[Unit]()).ifThenElse("mutable." ++ keyed("{}+"), (if (form.has("()")) draco.drake.Present[Unit](()) else draco.drake.Absent[Unit]()).ifThenElse(applied, (if (form.has("<:")) draco.drake.Present[Unit](()) else draco.drake.Absent[Unit]()).ifThenElse(bound("<:"), (if (form.has(">:")) draco.drake.Present[Unit](()) else draco.drake.Absent[Unit]()).ifThenElse(bound(">:"), form.textOrEmpty.fold("", named))))))))))
    override lazy val typeDefinition: TypeDefinition = TypeSpellingOf.typeDefinition
  }

  lazy val Null: TypeSpellingOf = apply(
    _form = Dracon.Null
  )


}
