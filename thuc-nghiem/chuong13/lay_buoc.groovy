// In kết quả và thời gian từng bước của mọi lần chạy
import org.jenkinsci.plugins.workflow.graph.*
import org.jenkinsci.plugins.workflow.graphanalysis.*
import org.jenkinsci.plugins.workflow.actions.*
def job = jenkins.model.Jenkins.get().getItemByFullName('cuahang/main')
job.builds.reverse().each { b ->
  println "Lần ${b.number}: ${b.result}, tổng ${(b.duration / 1000) as int} s"
  def nut = new DepthFirstScanner().allNodes(b.execution).findAll { it instanceof BlockStartNode && it.getAction(LabelAction) && !it.getAction(ThreadNameAction) }
  nut.sort { it.id as int }.each { n ->
    def ket = b.execution.getNode(n.endNode ? n.endNode.id : n.id)
    def ten = n.displayName, giay = ((TimingAction.getStartTime(ket) - TimingAction.getStartTime(n)) / 1000) as int
    println "  ${ten}: ${giay} s" + (n.endNode?.error ? ' (hỏng hoặc bị bỏ qua)' : '')
  }
}
null
