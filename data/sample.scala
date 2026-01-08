object Test {
  def foo(): Unit = {
    if (true) {
       println("Hello")
    } else {
       println("World")
    }
  }

  def bar(x: Int): Int = {
     x match {
       case 1 => 1
       case 2 => 2
       case _ => 0
     }
  }
}
