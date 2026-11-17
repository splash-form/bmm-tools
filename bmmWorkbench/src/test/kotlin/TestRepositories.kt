import org.splashform.bmmCompiler.BmmEnv
import org.splashform.bmmRepository.BmmRepository
import org.splashform.bmmModel.metaModel.model.BmmModel
import java.io.File

/**
 * Compile the BMM repository at [path] in a [BmmRepository] added to the [BmmEnv] (as the
 * workbench does, so that the views finding a class's repository there find it); its models,
 * keyed by model id.
 */
fun compileRepository(path: String): Map<String, BmmModel> {
    val repository = BmmRepository(File(path).name, path)
    BmmEnv.addRepository(repository)
    repository.bmmCompiler.loadRepository()
    return repository.bmmModels
}
