package interpreter

/** définition d'une exception pour le cas des listes vides
  */
case object ExceptionListeVide extends Exception

/** définition d'une exception pour le cas des listes de tailles différentes
  */
case object ExceptionListesDeLongueursDifferentes extends Exception


object Interpreter {

  /** UN INTERPRETER POUR LE LANGAGE WHILE
    */

  /** GESTION DE LA MEMOIRE DE L'INTERPRETEUR
    */

  /** définition d'un type Memory pour représenter une mémoire
    */
  type Memory = Map[Variable, Value]

  /** @param v
    *   : une variable
    * @param mem
    *   : une mémoire
    * @return
    *   m(v), c'est-à-dire la valeur de la variable v dans la mémoire mem, la
    *   valeur par défaut si la variable v n'est pas présente dans la mémoire
    *   mem
    */
  def lookUp(v: Variable, mem: Memory): Value = 
    mem.getOrElse(v,NlValue)

  /** @param v
    *   : une variable
    * @param d
    *   : une valeur
    * @param mem
    *   : une mémoire
    * @return
    *   la mémoire modifiée par l'affectation [v->d]
    */
  
  def assign(v: Variable, d: Value, mem: Memory): Memory = {
    mem + (v -> d)
  }


  /** TRAITEMENT DES EXPRESSIONS DU LANGAGE WHILE
    */

  /** @param expression
    *   : un AST décrivant une expression du langage WHILE
    * @return
    *   la valeur de l'expression
    */
    def interpreterExpr(expression: Expression, mem: Memory): Value = 
      expression match {
        // Si l'expression est vide (Nl), renvoie la valeur NlValue
        case Nl => NlValue

        // Si l'expression est une constante, renvoie la valeur associée
        case Cst(name) => CstValue(name)

        // Si l'expression est une variable, renvoie la valeur associée à cette variable dans la mémoire
        case VarExp(name) => lookUp(Var(name), mem)

        // Si l'expression est une liste (Cons), évalue récursivement les deux arguments
        case Cons(arg1, arg2) => ConsValue(interpreterExpr(arg1, mem), interpreterExpr(arg2, mem))

        // Si l'expression est une égalité (Eq), compare les valeurs des deux arguments
        case Eq(arg1, arg2) => 
          if (interpreterExpr(arg1,mem) == interpreterExpr(arg2,mem)) then CstValue("true") 
          else NlValue

        // Si l'expression est une tête (Hd), renvoie la tête de la liste
        case Hd(arg) => arg match
          // Si l'argument est une liste (Cons), renvoie la tête de la liste
          case Cons(arg1,arg2) => arg1 match
            case VarExp(name) => lookUp(Var(name), mem)
            case Cst(name) => CstValue(name)
            case _ => NlValue
          // Si l'argument est une variable, renvoie la tête de la liste associée à cette variable dans la mémoire
          case VarExp(name) => lookUp(Var(name),mem) match
            case ConsValue(arg1, arg2) => arg1
            case _ => NlValue
          case _ => NlValue

        // Si l'expression est une queue (Tl), renvoie la queue de la liste
        case Tl(arg) => arg match
          // Si l'argument est une liste (Cons), renvoie la queue de la liste
          case Cons(arg1,arg2) => arg2 match
            case VarExp(name) => lookUp(Var(name), mem)
            case Cst(name) => CstValue(name)
            case _ => NlValue
          // Si l'argument est une variable, renvoie la queue de la liste associée à cette variable dans la mémoire
          case VarExp(name) => lookUp(Var(name),mem) match
            case ConsValue(arg1, arg2) => arg2
            case _ => NlValue
          case _ => NlValue
    }  
    
  
    /** La fonction interpreterExpr ci-dessus calcule la valeur associée à une
    * expression ; il peut être utile de produire à l'inverse une expression
    * associée à une valeur. La fonction valueToExpression ci-dessous construira
    * l'expression la plus simple associée à une valeur
    *
    * @param value
    *   : une valeur du langage WHILE
    * @return
    *   l'AST décrivant l'expression de cette valeur
    */
  def valueToExpression(value: Value): Expression = 
    value match
      case ConsValue(arg1, arg2) =>Cons(valueToExpression(arg1),valueToExpression(arg2))
      case CstValue(name) => Cst(name)
      case NlValue => Nl
    


  /** TRAITEMENT DES COMMANDES DU LANGAGE WHILE
    */

  /** @param command
    *   : un AST décrivant une commande du langage WHILE
    * @param memory
    *   : une mémoire
    * @return
    *   la mémoire après l'interprétation de la commande
    */
  def interpreterCommand(command: Command, memory: Memory): Memory = {
    command match {
      case Nop => memory
      
      // Affectation d'une variable : évalue l'expression et assigne sa valeur à la variable
      case Set(variable, expression) => 
        val value = interpreterExpr(expression, memory)
        assign(variable, value, memory)
      
      // Boucle While : exécute répétitivement un bloc de commandes tant qu'une condition est vraie
      case While(condition, body) => 
        val condValue = interpreterExpr(condition, memory)
        condValue match {
          // Si la condition est fausse (NlValue), termine la boucle
          case NlValue => memory 
          // Sinon, exécute le corps puis réexécute la boucle While avec la mémoire mise à jour
          case _ => 
            val updatedMemory = interpreterCommands(body, memory)
            interpreterCommand(While(condition, body), updatedMemory)
        }
      
      // Boucle For : parcourt une liste et exécute un bloc de commandes pour chaque élément
      case For(count, body) =>
        val countValue = interpreterExpr(count, memory)
        countValue match {
          // Si la liste est vide, termine la boucle
          case NlValue => memory
          // Si c'est une liste non-vide, exécute le corps puis continue avec le reste de la liste
          case ConsValue(head, tail) =>
            val updatedMemory = interpreterCommands(body, memory)
            interpreterCommand(For(valueToExpression(tail), body), updatedMemory)
          // Pour les autres valeurs (CstValue par exemple), exécute le corps une seule fois
          case _ => interpreterCommands(body, memory)
        }
      
      // Condition If : exécute un bloc de commandes si la condition est vraie, sinon un autre bloc
      case If(condition, thenCmds, elseCmds) => 
        val condValue = interpreterExpr(condition, memory)
        condValue match {
          // Si la condition est fausse (NlValue), exécute le bloc else
          case NlValue => interpreterCommands(elseCmds, memory)
          // Sinon, exécute le bloc then
          case _ => interpreterCommands(thenCmds, memory)
        }
    }
  }

  /** @param commands
    *   : une liste non vide d'AST décrivant une liste non vide de commandes du
    *   langage WHILE
    * @param memory
    *   : une mémoire
    * @return
    *   la mémoire après l'interprétation de la liste de commandes
    */
  def interpreterCommands(commands: List[Command], memory: Memory): Memory = {
    if (commands.isEmpty) {
      // Si la liste de commandes est vide, retourner la mémoire inchangée
      memory
    } else {
      // Sinon, exécuter la première commande, puis appeler récursivement sur le reste
      val newMemory = interpreterCommand(commands.head, memory)
      interpreterCommands(commands.tail, newMemory)
    }
  }

  /** TRAITEMENT DES PROGRAMMES DU LANGAGE WHILE
    */

  /** @param vars
    *   : une liste non vide décrivant les variables d'entrée d'un programme du
    *   langage WHILE
    * @param vals
    *   : une liste non vide de valeurs
    * @return
    *   une mémoire associant chaque valeur à la variable d'entrée correspondant
    */
  def interpreterMemorySet(variables: List[Variable], values: List[Value]): Memory = {
    // Vérification que les listes de variables et de valeurs ne sont pas vides
    if (variables.isEmpty || values.isEmpty) throw ExceptionListeVide
    
    // Vérification que les listes de variables et de valeurs ont la même longueur
    if (variables.length != values.length) throw ExceptionListesDeLongueursDifferentes
    
    // Création d'une liste d'associations entre variables et valeurs et conversion en mémoire (Map)
    val associations = variables.zip(values)
    val memory = associations.toMap
    memory
  }


  /** @param vars
    *   : une liste non vide décrivant les variables de sortie d'un programme du
    *   langage WHILE
    * @param memory
    *   : une mémoire
    * @return
    *   la liste des valeurs des variables de sortie
    */
  def interpreterMemoryGet(variables: List[Variable], memory: Memory): List[Value] = {
    // Vérification que la liste de variables n'est pas vide
    if (variables.isEmpty) throw ExceptionListeVide

    // Récupération des valeurs associées aux variables dans la mémoire
    val values = variables.map(variable => lookUp(variable, memory))
    values
  }

  
  /** @param program
    *   : un AST décrivant un programme du langage WHILE
    * @param vals
    *   : une liste de valeurs
    * @return
    *   la liste des valeurs des variables de sortie
    */
    def interpreter(program: Program, vals: List[Value]): List[Value] = {
      program match {
        case Progr(in, body, out) =>
          // Vérification que la liste d'entrée et la liste de valeurs ne sont pas vides
          val initialMemory = interpreterMemorySet(in, vals)

          // Exécution du programme avec la mémoire initiale et récupération des valeurs de sortie
          val finalMemory = interpreterCommands(body, initialMemory)
          interpreterMemoryGet(out, finalMemory)
      }
    }
}